package com.example.booking.event;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService service;
    private final LiveSeats liveSeats;

    public EventController(EventService service, LiveSeats liveSeats) {
        this.service = service;
        this.liveSeats = liveSeats;
    }

    public record EventResponse(UUID id, String name, String venue, String city, String category,
                                int durationMinutes, String description, Instant startsAt,
                                long fromPaise) {
        static EventResponse from(EventService.EventView view) {
            Event e = view.event();
            return new EventResponse(e.getId(), e.getName(), e.getVenue(), e.getCity(), e.getCategory(),
                    e.getDurationMinutes(), e.getDescription(), e.getStartsAt(), view.fromPaise());
        }
    }

    public record SeatResponse(UUID id, String row, int number, long pricePaise, SeatStatus status) {
        static SeatResponse from(EventService.SeatView view) {
            Seat s = view.seat();
            return new SeatResponse(s.getId(), s.getRowLabel(), s.getSeatNumber(),
                    s.getPricePaise(), view.status());
        }
    }

    @GetMapping
    public List<EventResponse> list() {
        return service.list().stream().map(EventResponse::from).toList();
    }

    @GetMapping("/{id}/seats")
    public List<SeatResponse> seats(@PathVariable("id") UUID id) {
        return service.seatMap(id).stream().map(SeatResponse::from).toList();
    }

    @GetMapping(path = "/{id}/live", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter live(@PathVariable("id") UUID id) {
        return liveSeats.watch(id);
    }
}