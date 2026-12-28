package com.example.booking.event;

import com.example.booking.event.EventController.SeatResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** Keeps a connection to every open seat map, and sends the seats whenever they change. */
@Component
public class LiveSeats implements MessageListener {
    private static final long TIMEOUT = Duration.ofMinutes(30).toMillis();
    private final EventService events;
    private final Map<UUID, Set<SseEmitter>> viewersByEvent = new ConcurrentHashMap<>();

    public LiveSeats(EventService events) {
        this.events = events;
    }

    // This and sendSeats are synchronized, so an older seat map can never arrive after a newer one.
    public synchronized SseEmitter watch(UUID eventId) {
        List<SeatResponse> seats = seatsOf(eventId);

        SseEmitter viewer = new SseEmitter(TIMEOUT);
        Set<SseEmitter> viewers = viewersByEvent.computeIfAbsent(eventId, id -> ConcurrentHashMap.newKeySet());
        viewers.add(viewer);
        viewer.onTimeout(viewer::complete); // the browser connects again by itself
        viewer.onCompletion(() -> viewers.remove(viewer));

        send(viewer, seats);
        return viewer;
    }

    /** Runs when any copy of the backend publishes a seat change. */
    @Override
    public void onMessage(Message message, byte[] pattern) {
        sendSeats(UUID.fromString(new String(message.getBody(), StandardCharsets.UTF_8)));
    }

    // Catches holds that ran out, since Redis removes those without telling anyone.
    // It also shows each browser that its connection still works.
    @Scheduled(fixedRate = 10, timeUnit = TimeUnit.SECONDS)
    public void refreshAll() {
        viewersByEvent.keySet().forEach(this::sendSeats);
    }

    private synchronized void sendSeats(UUID eventId) {
        Set<SseEmitter> viewers = viewersByEvent.getOrDefault(eventId, Set.of());
        if (viewers.isEmpty()) {
            return;
        }
        // Read the seats once, however many people are watching.
        List<SeatResponse> seats = seatsOf(eventId);
        viewers.removeIf(viewer -> !send(viewer, seats));
    }

    // Without this, stopping the backend would wait for every open seat map.
    @EventListener(ContextClosedEvent.class)
    public void closeAll() {
        viewersByEvent.values().forEach(viewers -> viewers.forEach(SseEmitter::complete));
    }

    private List<SeatResponse> seatsOf(UUID eventId) {
        return events.seatMap(eventId).stream().map(SeatResponse::from).toList();
    }

    private static boolean send(SseEmitter viewer, List<SeatResponse> seats) {
        try {
            viewer.send(seats, MediaType.APPLICATION_JSON);
            return true;
        } catch (IOException | IllegalStateException e) {
            return false; // this person closed the page
        }
    }
}