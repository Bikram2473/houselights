package com.example.booking.hold;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/holds")
public class HoldController {
    private final HoldService service;

    public HoldController(HoldService service) {
        this.service = service;
    }

    public record HoldRequest(@NotNull UUID eventId, @NotEmpty @Size(max = 6) List<@NotNull UUID> seatIds) { }
    public record HoldResponse(UUID id, long secondsLeft) { }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HoldResponse create(@AuthenticationPrincipal Jwt token, @Valid @RequestBody HoldRequest request) {
        Hold hold = service.create(UUID.fromString(token.getSubject()), request.eventId(), request.seatIds());
        return new HoldResponse(hold.id(), HoldService.LIFETIME.toSeconds());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void release(@AuthenticationPrincipal Jwt token, @PathVariable("id") UUID id) {
        service.release(UUID.fromString(token.getSubject()), id);
    }
}
