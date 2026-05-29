package com.microservices.productservice.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonPropertyOrder({"status", "message", "data"})
public class ApiResponse<T> {
    private Integer status;

    private String message;

    private T data;
}
