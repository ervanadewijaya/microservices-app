package com.microservices.productservice.kafka.event;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductActivityEvent {

    private String transactionNumber;

    private Long productId;

    private Long userId;

    private String action;

    private String description;
}
