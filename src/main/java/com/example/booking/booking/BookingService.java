package com.example.booking.booking;

import com.example.booking.common.ApiException;
import com.example.booking.event.Event;
import com.example.booking.event.EventRepository;
import com.example.booking.event.Seat;
import com.example.booking.event.SeatChanges;
import com.example.booking.event.SeatRepository;
import com.example.booking.hold.Hold;
import com.example.booking.hold.HoldStore;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final BookedSeatRepository bookedSeats;
    private final SeatRepository seats;
    private final EventRepository events;
    private final HoldStore holds;
    private final SeatChanges changes;
    private final TransactionTemplate transaction;

    public BookingService(BookingRepository bookings, BookedSeatRepository bookedSeats,
                          SeatRepository seats, EventRepository events, HoldStore holds,
                          SeatChanges changes, TransactionTemplate transaction) {
        this.bookings = bookings;
        this.bookedSeats = bookedSeats;
        this.seats = seats;
        this.events = events;
        this.holds = holds;
        this.changes = changes;
        this.transaction = transaction;
    }

    public Booking pay(UUID userId, UUID holdId) {
        Optional<Hold> hold = holds.find(holdId).filter(h -> h.userId().equals(userId));
        if (hold.isEmpty()) {
            // Either this hold was already paid for, or its 5 minutes are over.
            return findPaid(userId, holdId).orElseThrow(() ->
                    new ApiException(HttpStatus.GONE, "Your hold has expired. Please pick your seats again."));
        }

        Booking booking;
        try {
            booking = transaction.execute(status -> save(hold.get()));
        } catch (DataIntegrityViolationException e) {
            // Either Pay was clicked twice, or the database stopped a second sale of the same seat.
            return findPaid(userId, holdId).orElseThrow(() ->
                    new ApiException(HttpStatus.CONFLICT, "One of these seats was just sold. You were not charged."));
        }
        // Only after the booking is safely stored.
        holds.release(hold.get());
        changes.publish(booking.getEventId());
        return booking;
    }

    @Transactional(readOnly = true)
    public List<Booking> listFor(UUID userId) {
        return bookings.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Booking cancel(UUID userId, UUID bookingId) {
        Booking booking = transaction.execute(status -> freeSeats(userId, bookingId));
        // Only after the change is stored. Any earlier, and people would be sent the old seats.
        changes.publish(booking.getEventId());
        return booking;
    }

    private Booking freeSeats(UUID userId, UUID bookingId) {
        Booking booking = bookings.findById(bookingId)
                .filter(b -> b.getUserId().equals(userId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found"));
        if (booking.getCancelledAt() != null) {
            return booking; // Cancel was clicked twice
        }

        Event event = events.findById(booking.getEventId()).orElseThrow();
        if (!event.getStartsAt().isAfter(Instant.now())) {
            throw new ApiException(HttpStatus.CONFLICT, "This event has already started, so it can't be cancelled");
        }

        // Deletes by booking and not by seat, so it can never remove the next buyer's seat.
        bookedSeats.deleteByBookingId(bookingId);
        booking.cancel();
        return booking;
    }

    private Booking save(Hold hold) {
        List<Seat> chosen = seats.findAllById(hold.seatIds());
        long total = chosen.stream().mapToLong(Seat::getPricePaise).sum();
        String labels = chosen.stream()
                .sorted(Comparator.comparing(Seat::getRowLabel).thenComparing(Seat::getSeatNumber))
                .map(Seat::getLabel)
                .collect(Collectors.joining(", "));

        Booking booking = bookings.save(
                new Booking(hold.userId(), hold.eventId(), hold.id(), labels, total));
        bookedSeats.saveAllAndFlush(hold.seatIds().stream()
                .map(seatId -> new BookedSeat(seatId, booking.getId()))
                .toList());
        return booking;
    }

    private Optional<Booking> findPaid(UUID userId, UUID holdId) {
        return bookings.findByHoldId(holdId).filter(booking -> booking.getUserId().equals(userId));
    }
}