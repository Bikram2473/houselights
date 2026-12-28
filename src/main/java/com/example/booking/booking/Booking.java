package com.example.booking.booking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "hold_id", nullable = false)
    private UUID holdId;

    /** For example "A1, A2". Kept here because a cancelled booking no longer owns its seats. */
    @Column(name = "seat_labels", nullable = false)
    private String seatLabels;

    @Column(name = "total_paise", nullable = false)
    private long totalPaise;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    protected Booking() {
    }

    public Booking(UUID userId, UUID eventId, UUID holdId, String seatLabels, long totalPaise) {
        this.userId = userId;
        this.eventId = eventId;
        this.holdId = holdId;
        this.seatLabels = seatLabels;
        this.totalPaise = totalPaise;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getEventId() {
        return eventId;
    }

    public String getSeatLabels() {
        return seatLabels;
    }

    public long getTotalPaise() {
        return totalPaise;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public void cancel() {
        this.cancelledAt = Instant.now();
    }
}