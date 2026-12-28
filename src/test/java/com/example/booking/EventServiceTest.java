package com.example.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.booking.common.ApiException;
import com.example.booking.event.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

@SpringBootTest
public class EventServiceTest {
    @Autowired
    EventService events;

    @Test
    void everySampleEventHas96SeatsInOrder() {
        assertEquals(8, events.list().size());

        UUID eventId = events.list().getFirst().event().getId();
        List<EventService.SeatView> seats = events.seatMap(eventId);

        assertEquals(96, seats.size());
        assertEquals("A1", seats.getFirst().seat().getLabel());
        assertEquals("H12", seats.getLast().seat().getLabel());
    }

    @Test
    void unknownEventIsNotFound() {
        assertThrows(ApiException.class, () -> events.seatMap(UUID.randomUUID()));
    }
}
