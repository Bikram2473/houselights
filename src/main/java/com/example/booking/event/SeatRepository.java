package com.example.booking.event;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SeatRepository extends JpaRepository<Seat, UUID> {
    List<Seat> findByEventIdOrderByRowLabelAscSeatNumberAsc(UUID eventId);

    @Query("select s.eventId as eventId, min(s.pricePaise) as pricePaise from Seat s group by s.eventId")
    List<LowestPrice> findLowestPrices();

    interface LowestPrice {
        UUID getEventId();

        Long getPricePaise();
    }
}