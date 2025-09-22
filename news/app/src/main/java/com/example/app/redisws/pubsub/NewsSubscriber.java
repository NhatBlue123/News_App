package com.example.app.redisws.pubsub;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class NewsSubscriber {

    private final SimpMessagingTemplate simpMessagingTemplate;

    public NewsSubscriber(SimpMessagingTemplate simpMessagingTemplate) {
        this.simpMessagingTemplate = simpMessagingTemplate;
    }

    public void handleMessage(String message) {
        simpMessagingTemplate.convertAndSend("/topic/news", message);
    }
}