package com.example.booking.booking;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BookingController {
    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    public record PayRequest(@NotNull UUID holdId) {
    }

    public record PayResponse(UUID id) {
    }

    public record BookingResponse(UUID id, UUID eventId, String seats, long totalPaise,
                                  Instant createdAt, Instant cancelledAt) {
        static BookingResponse from(Booking b) {
            return new BookingResponse(b.getId(), b.getEventId(), b.getSeatLabels(),
                    b.getTotalPaise(), b.getCreatedAt(), b.getCancelledAt());
        }
    }

    @PostMapping("/bookings")
    public PayResponse pay(@AuthenticationPrincipal Jwt token, @Valid @RequestBody PayRequest request) {
        return new PayResponse(service.pay(userId(token), request.holdId()).getId());
    }

    @GetMapping("/me/bookings")
    public List<BookingResponse> mine(@AuthenticationPrincipal Jwt token) {
        return service.listFor(userId(token)).stream().map(BookingResponse::from).toList();
    }

    @PostMapping("/me/bookings/{id}/cancel")
    public BookingResponse cancel(@AuthenticationPrincipal Jwt token, @PathVariable UUID id) {
        return BookingResponse.from(service.cancel(userId(token), id));
    }

    private static UUID userId(Jwt token) {
        return UUID.fromString(token.getSubject());
    }
}