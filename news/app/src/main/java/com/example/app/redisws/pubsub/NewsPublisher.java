package com.example.app.redisws.pubsub;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class NewsPublisher {
    private final StringRedisTemplate redisTemplate;

    public NewsPublisher(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void publish(String message) {
        redisTemplate.convertAndSend("news-channel", message);
    }
}