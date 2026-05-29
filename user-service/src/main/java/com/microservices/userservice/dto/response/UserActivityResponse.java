package com.microservices.userservice.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@JsonPropertyOrder({"id", "transactionNumber", "userId", "productId", "action", "description", "createdAt"})
public class UserActivityResponse {

    private Long id;

    private String transactionNumber;

    private Long userId;

    private Long productId;

    private String action;

    private String description;

    private LocalDateTime createdAt;
}
