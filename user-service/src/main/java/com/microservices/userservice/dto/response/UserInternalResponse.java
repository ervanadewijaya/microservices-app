package com.microservices.userservice.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserInternalResponse {

    private Long id;

    private String ktpNumber;

    private String fullName;

    private String email;
}
