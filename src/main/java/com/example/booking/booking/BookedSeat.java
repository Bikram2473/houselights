package com.example.booking.booking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "booked_seats")
public class BookedSeat implements Persistable<UUID> {

    @Id
    @Column(name = "seat_id")
    private UUID seatId;

    @Column(name = "booking_id", nullable = false)
    private UUID bookingId;

    protected BookedSeat() {
    }

    public BookedSeat(UUID seatId, UUID bookingId) {
        this.seatId = seatId;
        this.bookingId = bookingId;
    }

    @Override
    public UUID getId() {
        return seatId;
    }

    // Always insert, never update. Otherwise save() could hand a sold seat to someone else.
    @Override
    public boolean isNew() {
        return true;
    }

    public UUID getSeatId() {
        return seatId;
    }

    public UUID getBookingId() {
        return bookingId;
    }
}