package com.microservices.userservice.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.util.List;

@Getter
@Builder
@JsonPropertyOrder({"ktpNumber", "fullName", "email", "phoneNumber", "age", "address", "products"})
public class UserResponse {

    private String ktpNumber;

    private String fullName;

    private String email;

    private String phoneNumber;

    private String address;

    private Integer age;

    private List<ProductInfo> products;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductInfo {
        private Long productId;
        private String productName;
    }
}
