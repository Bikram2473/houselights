package com.example.booking.event;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class LiveSeatsConfig {
    @Bean
    public RedisMessageListenerContainer seatChangeListener(RedisConnectionFactory redis, LiveSeats liveSeats) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(redis);
        container.addMessageListener(liveSeats, new ChannelTopic(SeatChanges.CHANNEL));
        return container;
    }
}