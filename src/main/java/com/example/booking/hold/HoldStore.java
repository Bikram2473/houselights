package com.example.booking.hold;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

@Component
public class HoldStore {
    // Holds every seat, or none of them. Redis runs a script without letting anything in between.
    // Each person has one hold per event, so a new hold replaces their old one.
    private static final RedisScript<Long> HOLD_ALL = RedisScript.of("""
            local oldId = redis.call('GET', KEYS[2])
            for i = 3, #KEYS do
                local owner = redis.call('GET', KEYS[i])
                if owner and owner ~= oldId then
                    return 0
                end
            end

            local old = oldId and redis.call('GET', 'hold:' .. oldId)
            if old then
                for seatId in string.gmatch(string.match(old, '[^|]+$'), '[^,]+') do
                    if redis.call('GET', 'seat:' .. seatId) == oldId then
                        redis.call('DEL', 'seat:' .. seatId)
                    end
                end
                redis.call('DEL', 'hold:' .. oldId)
            end

            for i = 2, #KEYS do
                redis.call('SET', KEYS[i], ARGV[1], 'EX', ARGV[3])
            end
            redis.call('SET', KEYS[1], ARGV[2], 'EX', ARGV[3])
            return 1
            """, Long.class);

    // Frees a seat only if this hold still owns it. KEYS[2] says which hold this person has.
    private static final RedisScript<Long> RELEASE = RedisScript.of("""
            for i = 2, #KEYS do
                if redis.call('GET', KEYS[i]) == ARGV[1] then
                    redis.call('DEL', KEYS[i])
                end
            end
            return redis.call('DEL', KEYS[1])
            """, Long.class);

    private final StringRedisTemplate redis;

    public HoldStore(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public boolean save(Hold hold, Duration lifetime) {
        Long saved = redis.execute(HOLD_ALL, keysOf(hold),
                hold.id().toString(), toText(hold), String.valueOf(lifetime.toSeconds()));
        return Long.valueOf(1).equals(saved);
    }

    public void release(Hold hold) {
        redis.execute(RELEASE, keysOf(hold), hold.id().toString());
    }

    public Optional<Hold> find(UUID holdId) {
        return Optional.ofNullable(redis.opsForValue().get(holdKey(holdId)))
                .map(text -> fromText(holdId, text));
    }

    public Set<UUID> findHeld(Collection<UUID> seatIds) {
        List<UUID> ids = List.copyOf(seatIds);
        List<String> owners = redis.opsForValue().multiGet(ids.stream().map(HoldStore::seatKey).toList());
        Set<UUID> held = new HashSet<>();
        for (int i = 0; i < ids.size(); i++) {
            if (owners.get(i) != null) {
                held.add(ids.get(i));
            }
        }

        return held;
    }

    private static List<String> keysOf(Hold hold) {
        List<String> keys = new ArrayList<>();
        keys.add(holdKey(hold.id()));
        keys.add("buyer:" + hold.userId() + ":" + hold.eventId());
        hold.seatIds().forEach(seatId -> keys.add(seatKey(seatId)));
        return keys;
    }

    private static String holdKey(UUID holdId) {
        return "hold:" + holdId;
    }

    private static String seatKey(UUID seatId) {
        return "seat:" + seatId;
    }

    // Stored as userId|eventId|seatId,seatId
    private static String toText(Hold hold) {
        String seats = hold.seatIds().stream().map(UUID::toString).collect(Collectors.joining(","));
        return hold.userId() + "|" + hold.eventId() + "|" + seats;
    }

    private static Hold fromText(UUID holdId, String text) {
        String[] parts = text.split("\\|");
        List<UUID> seatIds = Arrays.stream(parts[2].split(",")).map(UUID::fromString).toList();

        return new Hold(holdId, UUID.fromString(parts[0]), UUID.fromString(parts[1]), seatIds);
    }
}