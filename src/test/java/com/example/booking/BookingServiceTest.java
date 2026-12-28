package com.example.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.booking.booking.BookingService;
import com.example.booking.common.ApiException;
import com.example.booking.event.EventService;
import com.example.booking.event.SeatStatus;
import com.example.booking.hold.Hold;
import com.example.booking.hold.HoldService;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;

import com.example.booking.user.User;
import com.example.booking.user.UserRepository;

@SpringBootTest
class BookingServiceTest {
    @Autowired
    HoldService holds;

    @Autowired
    BookingService bookings;

    @Autowired
    EventService events;

    @Autowired
    UserRepository users;

    @Autowired
    JdbcTemplate db;

    @Autowired
    StringRedisTemplate redis;

    UUID eventId;
    UUID seat1;
    UUID seat2;
    UUID asha;
    UUID ravi;

    // Every test gets its own event with two seats, so the sample events stay untouched.
    @BeforeEach
    void setUp() {
        eventId = UUID.randomUUID();
        seat1 = UUID.randomUUID();
        seat2 = UUID.randomUUID();
        db.update("INSERT INTO events (id, name, venue, starts_at) VALUES (?, 'Test', 'Test', now() + interval '1 day')", eventId);
        db.update("INSERT INTO seats VALUES (?, ?, 'A', 1, 50000), (?, ?, 'A', 2, 50000)",
                seat1, eventId, seat2, eventId);
        asha = newUser("Asha");
        ravi = newUser("Ravi");
    }

    @AfterEach
    void cleanUp() {
        db.update("DELETE FROM booked_seats WHERE seat_id IN (?, ?)", seat1, seat2);
        db.update("DELETE FROM bookings WHERE event_id = ?", eventId);
        db.update("DELETE FROM seats WHERE event_id = ?", eventId);
        db.update("DELETE FROM events WHERE id = ?", eventId);
        redis.delete(List.of("seat:" + seat1, "seat:" + seat2));
    }

    @Test
    void only1Of50PeopleGetsTheSeat() throws Exception {
        int succeeded = 0;
        try (ExecutorService pool = Executors.newFixedThreadPool(50)) {
            List<Future<Hold>> results = new ArrayList<>();
            for (int i = 0; i < 50; i++) {
                results.add(pool.submit(() -> holds.create(UUID.randomUUID(), eventId, List.of(seat1))));
            }
            for (Future<Hold> result : results) {
                try {
                    result.get();
                    succeeded++;
                } catch (ExecutionException e) {
                    assertEquals(ApiException.class, e.getCause().getClass());
                }
            }
        }
        assertEquals(1, succeeded);
    }

    @Test
    void holdsAllSeatsOrNone() {
        holds.create(asha, eventId, List.of(seat2));

        assertThrows(ApiException.class, () -> holds.create(ravi, eventId, List.of(seat1, seat2)));
        assertEquals(SeatStatus.AVAILABLE, statusOfSeat1());
    }

    @Test
    void releasedSeatIsFreeAgain() {
        Hold hold = holds.create(asha, eventId, List.of(seat1));
        holds.release(ravi, hold.id());
        assertEquals(SeatStatus.HELD, statusOfSeat1());

        holds.release(asha, hold.id());
        assertEquals(SeatStatus.AVAILABLE, statusOfSeat1());
    }

    @Test
    void payingTwiceMakesOneBooking() {
        Hold hold = holds.create(asha, eventId, List.of(seat1, seat2));
        UUID first = bookings.pay(asha, hold.id()).getId();
        UUID second = bookings.pay(asha, hold.id()).getId();

        assertEquals(first, second);
        assertEquals("A1, A2", bookings.listFor(asha).getFirst().getSeatLabels());
        assertEquals(SeatStatus.BOOKED, statusOfSeat1());
    }

    @Test
    void nobodyCanPayWithSomeoneElsesHold() {
        Hold hold = holds.create(asha, eventId, List.of(seat1));

        ApiException e = assertThrows(ApiException.class, () -> bookings.pay(ravi, hold.id()));
        assertEquals(HttpStatus.GONE, e.getStatus());
    }

    @Test
    void databaseStopsASecondSaleEvenIfRedisForgets() {
        Hold ashasHold = holds.create(asha, eventId, List.of(seat1));
        redis.delete("seat:" + seat1); // pretend Redis lost the seat
        Hold ravisHold = holds.create(ravi, eventId, List.of(seat1));

        bookings.pay(ravi, ravisHold.id());
        ApiException e = assertThrows(ApiException.class, () -> bookings.pay(asha, ashasHold.id()));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void cancelledSeatCanBeBoughtByTheNextPerson() {
        UUID ashasBooking = bookings.pay(asha, holds.create(asha, eventId, List.of(seat1)).id()).getId();
        bookings.cancel(asha, ashasBooking);
        assertEquals(SeatStatus.AVAILABLE, statusOfSeat1());

        bookings.pay(ravi, holds.create(ravi, eventId, List.of(seat1)).id());
        bookings.cancel(asha, ashasBooking); // a second click must not free Ravi's seat
        assertEquals(SeatStatus.BOOKED, statusOfSeat1());
        assertEquals("A1", bookings.listFor(asha).getFirst().getSeatLabels());
    }

    @Test
    void nobodyCanCancelSomeoneElsesBooking() {
        UUID booking = bookings.pay(asha, holds.create(asha, eventId, List.of(seat1)).id()).getId();

        ApiException e = assertThrows(ApiException.class, () -> bookings.cancel(ravi, booking));
        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
        assertEquals(SeatStatus.BOOKED, statusOfSeat1());
    }

    @Test
    void cannotCancelAfterTheEventStarts() {
        UUID booking = bookings.pay(asha, holds.create(asha, eventId, List.of(seat1)).id()).getId();
        db.update("UPDATE events SET starts_at = now() - interval '1 minute' WHERE id = ?", eventId);

        ApiException e = assertThrows(ApiException.class, () -> bookings.cancel(asha, booking));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void newHoldReplacesTheOldOne() {
        Hold first = holds.create(asha, eventId, List.of(seat1));
        holds.create(asha, eventId, List.of(seat2));

        assertEquals(SeatStatus.AVAILABLE, statusOfSeat1());
        assertThrows(ApiException.class, () -> bookings.pay(asha, first.id()));
    }

    private SeatStatus statusOfSeat1() {
        return events.seatMap(eventId).getFirst().status();
    }

    private UUID newUser(String name) {
        return users.save(new User(name, "user-" + UUID.randomUUID() + "@example.com", "no-password")).getId();
    }
}