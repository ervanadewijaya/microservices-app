package com.microservices.userservice.kafka.event;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserActivityEvent {

    private String transactionNumber;

    private Long userId;

    private Long productId;

    private String action;

    private String description;
}
