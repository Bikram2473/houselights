package com.example.booking.auth;

import com.example.booking.common.ApiException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;

/** Sends 6-digit codes by email and checks them. They live in Redis and disappear after 10 minutes. */
@Component
public class EmailCodes {
    public enum Purpose { SIGNUP, RESET }
    private static final Logger log = LoggerFactory.getLogger(EmailCodes.class);
    private static final Duration LIFETIME = Duration.ofMinutes(10);
    private static final Duration TIME_BETWEEN_EMAILS = Duration.ofMinutes(1);
    private static final int MAX_TRIES = 5;
    private final SecureRandom random = new SecureRandom();
    private final StringRedisTemplate redis;
    private final EmailSender emails;

    public EmailCodes(StringRedisTemplate redis, EmailSender emails) {
        this.redis = redis;
        this.emails = emails;
    }

    /** Saves a code together with some details, which use() gives back once the code is entered. */
    public UUID create(Purpose purpose, String email, Map<String, String> details, boolean shouldEmail) {
        String waitKey = "code-wait:" + purpose + ":" + email;
        if (!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(waitKey, "sent", TIME_BETWEEN_EMAILS))) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "We just sent a code to this email. Please wait a minute before asking for another.");
        }

        UUID id = UUID.randomUUID();
        String code = "%06d".formatted(random.nextInt(1_000_000));
        Map<String, String> saved = new HashMap<>(details);
        saved.put("email", email);
        saved.put("code", code);
        redis.opsForHash().putAll(key(purpose, id), saved);
        redis.expire(key(purpose, id), LIFETIME);

        if (shouldEmail) {
            try {
                emails.sendCode(email, code);
            } catch (MailException e) {
                log.error("Could not send a code", e);
                redis.delete(waitKey);
                throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                        "We could not send the email right now. Please try again in a few minutes.");
            }
        }
        return id;
    }

    /** Returns the saved details if the code is right. A code works only once. */
    public Map<String, String> use(Purpose purpose, UUID id, String code) {
        String key = key(purpose, id);
        HashOperations<String, String, String> hashes = redis.opsForHash();
        Map<String, String> saved = hashes.entries(key);
        if (saved.isEmpty()) {
            throw expired();
        }
        // Count first and compare after, so sending many guesses at once does not help.
        if (hashes.increment(key, "tries", 1) > MAX_TRIES) {
            redis.delete(key);
            throw new ApiException(HttpStatus.GONE, "Too many wrong codes. Please ask for a new one.");
        }
        if (!saved.get("code").equals(code)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "That code is not right. Please check it and try again.");
        }
        // Only one request can delete the key, so two at the same time can't both use the code.
        if (!Boolean.TRUE.equals(redis.delete(key))) {
            throw expired();
        }
        return saved;
    }

    private static String key(Purpose purpose, UUID id) {
        return "code:" + purpose + ":" + id;
    }

    private static ApiException expired() {
        return new ApiException(HttpStatus.GONE, "This code has expired. Please ask for a new one.");
    }
}