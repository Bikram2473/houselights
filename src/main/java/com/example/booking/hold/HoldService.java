package com.example.booking.hold;

import com.example.booking.booking.BookedSeatRepository;
import com.example.booking.common.ApiException;
import com.example.booking.event.Seat;
import com.example.booking.event.SeatChanges;
import com.example.booking.event.SeatRepository;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class HoldService {
    public static final Duration LIFETIME = Duration.ofMinutes(5);
    private final HoldStore store;
    private final SeatRepository seats;
    private final BookedSeatRepository bookedSeats;
    private final SeatChanges changes;

    public HoldService(HoldStore store, SeatRepository seats, BookedSeatRepository bookedSeats,
                       SeatChanges changes) {
        this.store = store;
        this.seats = seats;
        this.bookedSeats = bookedSeats;
        this.changes = changes;
    }

    public Hold create(UUID userId, UUID eventId, List<UUID> requestedSeatIds) {
        List<UUID> seatIds = requestedSeatIds.stream().distinct().toList();
        List<Seat> found = seats.findAllById(seatIds);
        if (found.size() != seatIds.size()
                || !found.stream().allMatch(seat -> seat.getEventId().equals(eventId))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "These seats are not part of this event");
        }

        Hold hold = new Hold(UUID.randomUUID(), userId, eventId, seatIds);
        if (!store.save(hold, LIFETIME)) {
            throw seatTaken();
        }
        // Check for sold seats after holding them, so nobody can buy one in between.
        if (bookedSeats.existsBySeatIdIn(seatIds)) {
            store.release(hold);
            throw seatTaken();
        }
        changes.publish(eventId);
        return hold;
    }

    public void release(UUID userId, UUID holdId) {
        store.find(holdId)
                .filter(hold -> hold.userId().equals(userId))
                .ifPresent(hold -> {
                    store.release(hold);
                    changes.publish(hold.eventId());
                });
    }

    private static ApiException seatTaken() {
        return new ApiException(HttpStatus.CONFLICT, "Someone just took one of these seats. Please pick again.");
    }
}