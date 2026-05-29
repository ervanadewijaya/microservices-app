package com.microservices.productservice.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@JsonPropertyOrder({"id", "productCode", "productName", "description", "price", "createdAt", "updatedAt"})
public class ProductResponse {

    private Long id;

    private String productCode;

    private String productName;

    private String description;

    private Double price;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
