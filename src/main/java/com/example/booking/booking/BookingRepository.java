package com.example.booking.booking;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    Optional<Booking> findByHoldId(UUID holdId);
    List<Booking> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
