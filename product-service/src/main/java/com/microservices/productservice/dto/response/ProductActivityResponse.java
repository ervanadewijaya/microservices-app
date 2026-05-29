package com.microservices.productservice.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@JsonPropertyOrder({"id", "transactionNumber", "productId", "userId", "action", "description", "createdAt"})
public class ProductActivityResponse {

    private Long id;

    private String transactionNumber;

    private Long productId;

    private Long userId;

    private String action;

    private String description;

    private LocalDateTime createdAt;
}
