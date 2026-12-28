package com.example.booking.booking;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookedSeatRepository extends JpaRepository<BookedSeat, UUID> {
    @Query("select b.seatId from BookedSeat b join Seat s on s.id = b.seatId where s.eventId = :eventId")
    Set<UUID> findSeatIdsByEventId(@Param("eventId") UUID eventId);

    boolean existsBySeatIdIn(Collection<UUID> seatIds);

    @Modifying
    @Query("delete from BookedSeat b where b.bookingId = :bookingId")
    void deleteByBookingId(@Param("bookingId") UUID bookingId);
}