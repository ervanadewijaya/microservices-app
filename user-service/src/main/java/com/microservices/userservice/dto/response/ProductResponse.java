package com.microservices.userservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Product detail as returned by product-service internal API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private Long id;

    private String productCode;

    private String productName;

    private String description;

    private Double price;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
