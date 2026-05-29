package com.microservices.productservice.kafka.producer;

import com.microservices.productservice.kafka.event.ProductActivityEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductKafkaProducer {

    private static final String TOPIC = "product-activity-topic";

    private final KafkaTemplate<String, ProductActivityEvent> kafkaTemplate;

    public void send(String productCode, ProductActivityEvent event) {
        log.info("SEND KAFKA key={} trx={} topic={}", productCode, event.getTransactionNumber(), TOPIC);
        kafkaTemplate.send(TOPIC, productCode, event);
    }
}
