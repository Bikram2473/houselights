package com.example.booking;

import com.example.booking.hold.Hold;
import com.example.booking.hold.HoldService;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;

// Starts the real web server, because a live connection can only be tested over HTTP.
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class LiveSeatsTest {
    @Value("${local.server.port}")
    int port;

    @Autowired
    HoldService holds;

    @Autowired
    JdbcTemplate db;

    @Autowired
    StringRedisTemplate redis;

    UUID eventId = UUID.randomUUID();
    UUID seatId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        db.update("INSERT INTO events (id, name, venue, starts_at) VALUES (?, 'Test', 'Test', now())", eventId);
        db.update("INSERT INTO seats VALUES (?, ?, 'A', 1, 50000)", seatId, eventId);
    }

    @AfterEach
    void cleanUp() {
        db.update("DELETE FROM seats WHERE event_id = ?", eventId);
        db.update("DELETE FROM events WHERE id = ?", eventId);
        redis.delete("seat:" + seatId);
    }

    @Test
    @Timeout(30)
    void viewerSeesASeatBeingHeldAndReleased() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(
                URI.create("http://localhost:" + port + "/events/" + eventId + "/live")).build();
        InputStream body = HttpClient.newHttpClient().send(request, BodyHandlers.ofInputStream()).body();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(body))) {
            waitFor(reader, "AVAILABLE");

            UUID asha = UUID.randomUUID();
            Hold hold = holds.create(asha, eventId, List.of(seatId));
            waitFor(reader, "HELD");

            holds.release(asha, hold.id());
            waitFor(reader, "AVAILABLE");
        }
    }

    // Reads messages until one has this status. The test fails if that takes more than 30 seconds.
    private static void waitFor(BufferedReader reader, String status) throws IOException {
        String line;
        do {
            line = reader.readLine();
        } while (!line.contains(status));
    }
}