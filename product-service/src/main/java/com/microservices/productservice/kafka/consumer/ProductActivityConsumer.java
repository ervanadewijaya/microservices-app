package com.microservices.productservice.kafka.consumer;

import com.microservices.productservice.entity.ProductActivity;
import com.microservices.productservice.kafka.event.ProductActivityEvent;
import com.microservices.productservice.repository.ProductActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductActivityConsumer {

    private final ProductActivityRepository productActivityRepository;

    @KafkaListener(topics = "product-activity-topic", groupId = "product-service-group")
    public void consume(ProductActivityEvent event) {
        log.info("CONSUME product-activity-topic trx={} action={}", event.getTransactionNumber(), event.getAction());

        ProductActivity activity = ProductActivity.builder()
                .transactionNumber(event.getTransactionNumber())
                .productId(event.getProductId())
                .userId(event.getUserId())
                .action(event.getAction())
                .description(event.getDescription())
                .build();

        productActivityRepository.save(activity);

        log.info("SAVED product activity trx={}", event.getTransactionNumber());
    }
}
