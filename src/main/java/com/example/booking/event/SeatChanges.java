package com.example.booking.event;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/** Tells every running copy of the backend that an event's seats have changed. */
@Component
public class SeatChanges {
    static final String CHANNEL = "seat-changes";
    private static final Logger log = LoggerFactory.getLogger(SeatChanges.class);
    private final StringRedisTemplate redis;

    public SeatChanges(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public void publish(UUID eventId) {
        try {
            redis.convertAndSend(CHANNEL, eventId.toString());
        } catch (RuntimeException e) {
            // A missed live update must never make a finished booking look like it failed.
            log.warn("Could not send the seat change for event {}", eventId, e);
        }
    }
}