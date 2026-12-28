package com.example.booking.event;

import com.example.booking.booking.BookedSeatRepository;
import com.example.booking.common.ApiException;
import com.example.booking.event.SeatRepository.LowestPrice;
import com.example.booking.hold.HoldStore;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {
    private final EventRepository events;
    private final SeatRepository seats;
    private final BookedSeatRepository bookedSeats;
    private final HoldStore holds;

    public EventService(EventRepository events, SeatRepository seats,
                        BookedSeatRepository bookedSeats, HoldStore holds) {
        this.events = events;
        this.seats = seats;
        this.bookedSeats = bookedSeats;
        this.holds = holds;
    }

    public record EventView(Event event, long fromPaise) { }
    public record SeatView(Seat seat, SeatStatus status) { }

    @Transactional(readOnly = true)
    public List<EventView> list() {
        Map<UUID, Long> prices = seats.findLowestPrices().stream()
                .collect(Collectors.toMap(LowestPrice::getEventId, LowestPrice::getPricePaise));
        return events.findAllByOrderByStartsAtAsc().stream()
                .map(event -> new EventView(event, prices.getOrDefault(event.getId(), 0L)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SeatView> seatMap(UUID eventId) {
        if (!events.existsById(eventId))
            throw new ApiException(HttpStatus.NOT_FOUND, "Event not found");

        List<Seat> all = seats.findByEventIdOrderByRowLabelAscSeatNumberAsc(eventId);
        // Holds first, then sold seats. The other way round could miss a seat that is paid for in between.
        Set<UUID> held = holds.findHeld(all.stream().map(Seat::getId).toList());
        Set<UUID> booked = bookedSeats.findSeatIdsByEventId(eventId);
        return all.stream()
                .map(seat -> new SeatView(seat, statusOf(seat.getId(), booked, held)))
                .toList();
    }

    private static SeatStatus statusOf(UUID seatId, Set<UUID> booked, Set<UUID> held) {
        if (booked.contains(seatId))
            return SeatStatus.BOOKED;

        return held.contains(seatId) ? SeatStatus.HELD : SeatStatus.AVAILABLE;
    }
}