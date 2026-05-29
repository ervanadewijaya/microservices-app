package com.microservices.userservice.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@JsonPropertyOrder({"ktpNumber", "fullName", "email", "phoneNumber", "age", "address", "products"})
public class UserDetailResponse {

    private String ktpNumber;

    private String fullName;

    private String email;

    private String phoneNumber;

    private String address;

    private Integer age;

    private List<ProductResponse> products;
}
