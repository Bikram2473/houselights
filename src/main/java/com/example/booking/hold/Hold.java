package com.example.booking.hold;

import java.util.List;
import java.util.UUID;

public record Hold(UUID id, UUID userId, UUID eventId, List<UUID> seatIds) { }
