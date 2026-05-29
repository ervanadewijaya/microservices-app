package com.microservices.userservice.mapper;

import com.microservices.userservice.dto.response.UserResponse;
import com.microservices.userservice.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .ktpNumber(user.getKtpNumber())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .address(user.getAddress())
                .age(user.getAge())
                .products(List.of())
                .build();
    }
}
