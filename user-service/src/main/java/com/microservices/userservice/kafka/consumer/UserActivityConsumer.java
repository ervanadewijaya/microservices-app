package com.microservices.userservice.kafka.consumer;

import com.microservices.userservice.entity.UserActivity;
import com.microservices.userservice.kafka.event.UserActivityEvent;
import com.microservices.userservice.repository.UserActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserActivityConsumer {

    private final UserActivityRepository userActivityRepository;

    @KafkaListener(topics = "user-activity-topic", groupId = "user-service-group")
    public void consume(UserActivityEvent event) {
        log.info("CONSUME user-activity-topic trx={} action={}", event.getTransactionNumber(), event.getAction());

        UserActivity activity = UserActivity.builder()
                .transactionNumber(event.getTransactionNumber())
                .userId(event.getUserId())
                .productId(event.getProductId())
                .action(event.getAction())
                .description(event.getDescription())
                .build();

        userActivityRepository.save(activity);

        log.info("SAVED user activity trx={}", event.getTransactionNumber());
    }
}
