import { duration, formatPaise, shortDate, time } from './format.js'
import Poster, { posterColor } from './Poster.jsx'

export default function EventPage({ event }) {
    return (
        <>
            <section className="event-banner" style={{ background: posterColor(event) }}>
                <div className="event-top">
                    <Poster event={event} />
                    <div>
                        <p>{event.category}</p>
                        <h1>{event.name}</h1>
                        <p>{event.venue}, {event.city}</p>
                    </div>
                </div>
            </section>

            <main className="event-body">
                <section>
                    <h2>About the event</h2>
                    <p>{event.description}</p>
                    <h2>Good to know</h2>
                    <ul>
                        <li>Your seats are held for 5 minutes while you pay.</li>
                        <li>You can book up to 6 seats at a time.</li>
                    </ul>
                </section>

                <aside>
                    <dl>
                        <dt>Date</dt><dd>{shortDate(event.startsAt)}</dd>
                        <dt>Time</dt><dd>{time(event.startsAt)}</dd>
                        <dt>Length</dt><dd>{duration(event.durationMinutes)}</dd>
                        <dt>Price</dt><dd>From {formatPaise(event.fromPaise)}</dd>
                    </dl>
                    <a className="primary" href={`#/event/${event.id}/seats`}>Book seats</a>
                </aside>
            </main>
        </>
    )
}