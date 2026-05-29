package com.microservices.productservice.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Builder
public class ErrorResponse {
    private Integer status;

    private String message;

    private LocalDateTime timestamp;

    private Map<String,String> errors;
}
