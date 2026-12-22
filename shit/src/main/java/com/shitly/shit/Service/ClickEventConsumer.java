package com.shitly.shit.Service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
public class ClickEventConsumer {

    private final ActivityService activityService;

    public ClickEventConsumer(ActivityService activityService) {
        this.activityService = activityService;
    }

    @PostConstruct
    public void init() {
        System.out.println("CLICK EVENT CONSUMER BEAN CREATED");
    }

    @KafkaListener(
        topics = "url-clicks",
        groupId = "sample-consumer-group"
    )
    public void consume(Long urlId) {

        System.out.println("KAFKA EVENT RECEIVED: " + urlId);

        activityService.onclickUpdate(urlId);
    }
}