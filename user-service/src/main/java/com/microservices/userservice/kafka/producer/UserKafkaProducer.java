package com.microservices.userservice.kafka.producer;

import com.microservices.userservice.kafka.event.UserActivityEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserKafkaProducer {

    private static final String TOPIC = "user-activity-topic";

    private final KafkaTemplate<String, UserActivityEvent> kafkaTemplate;

    public void send(String ktpNumber, UserActivityEvent event) {
        log.info("SEND KAFKA key={} trx={} topic={}", ktpNumber, event.getTransactionNumber(), TOPIC);
        kafkaTemplate.send(TOPIC, ktpNumber, event);
    }
}
