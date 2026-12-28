<h1 align="center">Houselights</h1>

<p align="center">
  <strong>Lights down. Show on. Your seat is safe while you pay.</strong><br>
  An event booking website where two people can never buy the same seat.
</p>

<p align="center">
  <img alt="Java 21" src="https://img.shields.io/badge/Java-21-e76f00?logo=openjdk&logoColor=white">
  <img alt="Spring Boot 4.1" src="https://img.shields.io/badge/Spring_Boot-4.1-6db33f?logo=springboot&logoColor=white">
  <img alt="PostgreSQL 16" src="https://img.shields.io/badge/PostgreSQL-16-4169e1?logo=postgresql&logoColor=white">
  <img alt="Redis 7" src="https://img.shields.io/badge/Redis-7-dc382d?logo=redis&logoColor=white">
  <img alt="React 19" src="https://img.shields.io/badge/React-19-149eca?logo=react&logoColor=white">
</p>

<p align="center">
  <a href="#the-problem">The problem</a> ·
  <a href="#architecture">Architecture</a> ·
  <a href="#how-a-booking-works">How it works</a> ·
  <a href="#run-it-yourself">Run it</a> ·
  <a href="#try-to-break-it">Try to break it</a> ·
  <a href="#api">API</a> ·
  <a href="#design-decisions">Design decisions</a>
</p>

![Two people looking at the same seat map. When Asha holds seats C5 and C6 on the left, they turn striped on Ravi's screen on the right.](docs/live-seats.gif)

<p align="center"><em>Asha (left) holds two seats. Ravi (right) sees it happen without refreshing, and is told that he lost C6.</em></p>

## The problem

A popular show goes on sale. Hundreds of people click the same seat in the same second. A simple booking site does this:

1. Check whether the seat is free. *It is, for everyone.*
2. Take the payment.
3. Save the booking. *Now two people own seat C5.*

Houselights is built around preventing that, and around three smaller problems that come with it:

| Problem | What Houselights does |
|---|---|
| Two people want the same seat | The first one to press **Hold** gets it for 5 minutes. Everyone else is refused. |
| Someone holds a seat and walks away | The hold expires by itself and the seat goes back on sale. |
| Someone double-clicks **Pay** | One booking is made, however many times the button is pressed. |
| The seat map on your screen is out of date | Every open seat map updates live. |

## Features

**For the customer**
- Browse events by city and category, and search by name or venue
- Pick exact seats on a live seat map, up to 6 at a time
- A 5-minute countdown while paying, which survives a page refresh
- Tickets with a QR code, ready to print or save as PDF
- Cancel any time before the event starts
- Sign up with an emailed code, reset a forgotten password, edit your profile
- Light and dark mode, and a layout that works on phones

**Behind the scenes**
- Seat holds in Redis that take every requested seat or none
- A database rule that makes a double sale impossible, even if Redis fails
- Live updates that still work with several copies of the backend running
- Email codes that expire, work once and allow only 5 wrong tries

<details>
<summary><strong>See more screenshots</strong></summary>
<br>

**Home page**

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/home-dark.png">
  <img alt="The home page, with a featured event, category filters and event posters" src="docs/home-light.png">
</picture>

**Seat map.** Striped seats are on hold and may come back. Grey seats are sold.

![The seat map with two seats picked and two seats on hold by someone else](docs/seat-map.png)

**Ticket**

![A ticket with the event, seats, price and QR code](docs/ticket.png)

</details>

## Architecture

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/architecture-dark.svg">
  <img alt="The React website talks to a Spring Boot application with four parts: accounts, bookings, holds and live seats. Holds are locked in Redis, sales are stored in PostgreSQL, and Redis announces seat changes that are pushed back to every browser." src="docs/architecture-light.svg">
</picture>

**[Open the interactive version](https://YOUR-USERNAME.github.io/houselights/architecture.html)** and click any box to see what it does.

Redis and PostgreSQL have different jobs:

- **Redis is fast and temporary.** It decides who gets to hold a seat, and it deletes old holds by itself.
- **PostgreSQL is the permanent record.** It decides who owns a seat, and it has the final say.

| Part | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4, Spring Security (JWT), Spring Data JPA, Flyway |
| Data | PostgreSQL 16, Redis 7 |
| Live updates | Server-Sent Events, Redis Pub/Sub |
| Frontend | React 19, Vite, plain CSS |
| Local setup | Docker Compose, Mailpit |

## How a booking works

```mermaid
sequenceDiagram
    actor Asha
    participant API as Spring Boot
    participant Redis
    participant DB as PostgreSQL
    actor Ravi

    Asha->>API: Hold C5 and C6
    API->>Redis: Lock both seats, or neither (Lua script)
    Redis-->>API: Locked for 5 minutes
    API->>DB: Are they already sold?
    DB-->>API: No
    API-->>Asha: Seats held, countdown starts
    API->>Redis: Announce that seats changed
    Redis-->>API: Seats changed
    API-->>Ravi: New seat map (live)

    Ravi->>API: Hold C6
    API->>Redis: Lock C6
    Redis-->>API: Already taken
    API-->>Ravi: 409, someone just took it

    Asha->>API: Pay
    API->>DB: Save booking and sold seats (one transaction)
    DB-->>API: Saved
    API->>Redis: Remove the hold
    API-->>Asha: Ticket
```

### The life of a seat

```mermaid
stateDiagram-v2
    [*] --> Available
    Available --> Held: someone holds it
    Held --> Available: 5 minutes pass, or they change seats
    Held --> Sold: they pay
    Sold --> Available: they cancel before the event
```

### Three layers that stop a double sale

<details>
<summary><strong>1. Redis holds every seat, or none of them</strong></summary>
<br>

Holding two seats with two separate commands could give you one seat and leave the other to someone else. So the check and the lock run inside **one Lua script**, and Redis runs a script without letting any other command in between.

Each seat is a key that expires after 5 minutes:

```
seat:<seatId>  →  <holdId>     expires in 300 seconds
```

Expiry needs no clean-up job. If someone closes the tab, Redis frees the seat on its own.

See [`HoldStore.java`](src/main/java/com/example/booking/hold/HoldStore.java).

</details>

<details>
<summary><strong>2. The database lets each seat be sold once</strong></summary>
<br>

Redis could restart and forget a hold. So the sale does not depend on Redis being right:

```sql
CREATE TABLE booked_seats (
    seat_id    UUID PRIMARY KEY REFERENCES seats (id),
    booking_id UUID NOT NULL REFERENCES bookings (id)
);
```

`seat_id` is the **primary key**, so a second sale of the same seat is rejected by PostgreSQL itself. There is a test that deletes the Redis key on purpose, lets two people pay for the same seat, and checks that only one succeeds.

</details>

<details>
<summary><strong>3. Paying twice makes one booking</strong></summary>
<br>

Each booking stores the ID of the hold it came from, and that column is `UNIQUE`. If the same payment arrives twice, the second one finds the first booking and returns it. The customer sees their ticket either way.

This is called **idempotency**: doing something twice has the same effect as doing it once.

</details>

### Live seat updates

```mermaid
flowchart LR
    A[Asha's browser] -- holds a seat --> B1[Backend copy 1]
    B1 -- event changed --> R((Redis Pub/Sub))
    R --> B1
    R --> B2[Backend copy 2]
    B2 -- new seat map --> C[Ravi's browser]
```

Asha and Ravi may be connected to different copies of the backend, so the change goes through Redis, where every copy hears it. Each copy reads the seat map **once** and sends it to everyone watching that event.

Holds that run out are the tricky case, because Redis deletes them without telling anyone. A refresh every 10 seconds catches those. It also lets the browser notice a dead connection: after 25 seconds of silence it reconnects.

### Database

```mermaid
erDiagram
    users ||--o{ bookings : makes
    events ||--o{ seats : has
    events ||--o{ bookings : "is booked in"
    bookings ||--o{ booked_seats : contains
    seats ||--o| booked_seats : "sold as"

    users {
        uuid id PK
        varchar email UK
        varchar password_hash
    }
    events {
        uuid id PK
        varchar name
        timestamptz starts_at
    }
    seats {
        uuid id PK
        uuid event_id FK
        bigint price_paise
    }
    bookings {
        uuid id PK
        uuid user_id FK
        uuid hold_id UK
        varchar seat_labels
        timestamptz cancelled_at
    }
    booked_seats {
        uuid seat_id PK
        uuid booking_id FK
    }
```

Money is stored in **paise** as a whole number, never as a decimal, so there are no rounding errors.

## Run it yourself

**You need:** Java 21, Maven, Node.js and Docker.

```bash
git clone https://github.com/YOUR-USERNAME/houselights.git
cd houselights

# 1. PostgreSQL, Redis and a pretend email inbox
docker compose up -d

# 2. The backend, on port 8082
mvn spring-boot:run
```

Then in a second terminal:

```bash
# 3. The website, on port 5174
cd frontend
npm install
npm run dev
```

Open **http://localhost:5174**. The sample events are added for you the first time the backend starts.

> **Signing up?** No real email is sent. Your 6-digit code is waiting at **http://localhost:8025**.

<details>
<summary><strong>Ports and settings</strong></summary>
<br>

| What | Port |
|---|---|
| Website | 5174 |
| Backend | 8082 |
| PostgreSQL | 5433 |
| Redis | 6379 |
| Mailpit inbox | 8025 |

Everything works without any settings. These are for a real deployment:

| Variable | Meaning |
|---|---|
| `JWT_SECRET` | Signs login tokens. **Always set your own outside your PC.** |
| `MAIL_HOST`, `MAIL_PORT` | Mail server, such as `smtp.gmail.com` and `587` |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Mail account. For Gmail, use an app password. |

</details>

<details>
<summary><strong>Something not working?</strong></summary>
<br>

| You see | Try |
|---|---|
| `class file version 65.0` | You are running an older Java. Point `JAVA_HOME` to Java 21. |
| `Could not reach the server` on the website | The backend is not running on port 8082. |
| `Port 8082 was already in use` | Another copy of the backend is running. Stop it first. |
| `We could not send the email` | Mailpit is not running. Run `docker compose up -d`. |

</details>

## Try to break it

Open the website in a normal window and a private window, with a different account in each.

- [ ] **Race for a seat.** Pick the same seat in both. Hold it in one, and watch the other.
- [ ] **Walk away.** Hold a seat and wait 5 minutes. It frees itself in the other window.
- [ ] **Refresh during checkout.** The countdown carries on from where it was.
- [ ] **Grab too many.** Use one account in two tabs and hold 6 seats in each. The second hold replaces the first.
- [ ] **Cancel a ticket.** The seats come back in the other window straight away.
- [ ] **Stop the backend** with a seat map open. The page says the connection was lost, then recovers when you start it again.

## Tests

```bash
docker compose up -d
mvn clean test
```

The tests use the real PostgreSQL and Redis, because the locking is what needs testing.

<details>
<summary><strong>What the 24 tests check</strong></summary>
<br>

| Area | Examples |
|---|---|
| Holds | 50 people want one seat and exactly 1 gets it. A hold takes all seats or none. A new hold replaces the old one. |
| Bookings | Paying twice makes one booking. The database stops a double sale even if Redis forgets. |
| Cancelling | A cancelled seat can be sold again. A late second click can't remove the next buyer's seat. Nobody can cancel someone else's booking. |
| Live seats | A viewer connected over HTTP sees a seat being held and released. |
| Accounts | No account exists before the code is entered. The right code is refused after 5 wrong ones. Weak passwords are refused. |

</details>

## API

<details>
<summary><strong>All endpoints</strong></summary>
<br>

| Method | Path | Login | What it does |
|---|---|---|---|
| `POST` | `/auth/signup` | | Emails a code |
| `POST` | `/auth/verify` | | Creates the account and logs in |
| `POST` | `/auth/login` | | Returns a token |
| `POST` | `/auth/forgot` | | Emails a reset code |
| `POST` | `/auth/reset` | | Sets a new password and logs in |
| `GET` | `/events` | | All events |
| `GET` | `/events/{id}/seats` | | Seats and their status |
| `GET` | `/events/{id}/live` | | Live seat updates (Server-Sent Events) |
| `POST` | `/holds` | Yes | Holds up to 6 seats for 5 minutes |
| `DELETE` | `/holds/{id}` | Yes | Lets the seats go |
| `POST` | `/bookings` | Yes | Pays for a hold |
| `GET` | `/me/bookings` | Yes | Your bookings |
| `POST` | `/me/bookings/{id}/cancel` | Yes | Cancels a booking |
| `GET` | `/me` | Yes | Your profile |
| `PATCH` | `/me` | Yes | Changes your name |
| `POST` | `/me/password` | Yes | Changes your password |

Send the token as `Authorization: Bearer <token>`.

**Example: hold a seat**

```http
POST /holds
Authorization: Bearer <token>
Content-Type: application/json

{ "eventId": "<event id>", "seatIds": ["<seat id>"] }
```

```json
{ "id": "<hold id>", "secondsLeft": 300 }
```

If someone else has the seat, the answer is `409 Conflict` with a message for the customer.

</details>

## Design decisions

<details>
<summary><strong>Why Redis for holds, and not just the database?</strong></summary>
<br>

A hold is short-lived, and most holds change or expire. In PostgreSQL that means many writes and a clean-up job for old rows. Redis deletes expired keys by itself and is built for quick reads and writes. The database is still there as the final check.

</details>

<details>
<summary><strong>Why Server-Sent Events, and not WebSockets?</strong></summary>
<br>

Only the server needs to push. The browser already has normal requests for everything it sends. Server-Sent Events are plain HTTP, so they are simpler to run and to secure.

</details>

<details>
<summary><strong>Why send the whole seat map, and not just the change?</strong></summary>
<br>

If a small change message is lost or arrives late, the map stays wrong. A full map is always correct, and a reconnecting browser needs no special handling. An event has 96 seats, so it is small. For a stadium, I would send only the changes and number them.

</details>

<details>
<summary><strong>Why announce the change only after the database commits?</strong></summary>
<br>

If the message went out first, every backend would read the seats before the change was saved and send everyone the old map.

</details>

<details>
<summary><strong>Why is an account created only after the code?</strong></summary>
<br>

The unfinished signup waits in Redis for 10 minutes and then disappears. The users table never fills up with fake or mistyped addresses.

</details>

## Known limits

- **Payments are a test.** No money moves and the events are made up.
- **Changing your password does not log out other devices.** A login token lasts up to 1 hour. Fixing this needs a way to cancel tokens.
- **One slow viewer can delay the others**, because each backend sends live updates one after another.
- **The QR code holds the booking ID**, but there is no check-in page to scan it yet.

## What's next

- [ ] Load test with real numbers
- [ ] Tests that run on every push with GitHub Actions
- [ ] A live demo
- [ ] A check-in page for staff, where each ticket works once

<details>
<summary><strong>Project structure</strong></summary>
<br>

```
houselights/
├── compose.yaml                 PostgreSQL, Redis and Mailpit
├── pom.xml
├── docs/                        Images and diagrams for this page
├── src/main/java/com/example/booking/
│   ├── auth/                    Signup, login, password reset, profile
│   ├── user/                    The user record
│   ├── event/                   Events, seats and live updates
│   ├── hold/                    Seat holds in Redis
│   ├── booking/                 Paying, tickets and cancelling
│   └── common/                  Error handling
├── src/main/resources/
│   ├── application.yml
│   └── db/migration/            Database changes, run by Flyway
├── src/test/                    Tests against real PostgreSQL and Redis
└── frontend/src/                React pages and components
```

</details>

---

<p align="center">Built to learn how real booking systems stay correct under pressure. Questions and suggestions are welcome in the issues.</p>
