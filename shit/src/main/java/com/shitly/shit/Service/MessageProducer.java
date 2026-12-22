package com.shitly.shit.Service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class MessageProducer {

    private final KafkaTemplate<String, Long> kafkaTemplate;

    private static final String TOPIC = "url-clicks";

    public MessageProducer(KafkaTemplate<String, Long> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(Long urlId) {
        kafkaTemplate.send(TOPIC, urlId.toString(), urlId);
    }
}
