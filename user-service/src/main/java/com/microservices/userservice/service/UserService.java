package com.microservices.userservice.service;

import com.microservices.userservice.dto.request.CreateUserRequest;
import com.microservices.userservice.dto.request.UpdateUserRequest;
import com.microservices.userservice.dto.response.UserActivityResponse;
import com.microservices.userservice.dto.response.UserDetailResponse;
import com.microservices.userservice.dto.response.UserInternalResponse;
import com.microservices.userservice.dto.response.UserResponse;

import java.util.List;

public interface UserService {

    List<UserResponse> getUsers();

    UserDetailResponse getUser(String ktpNumber);

    UserResponse createUser(CreateUserRequest request);

    UserResponse updateUser(String ktpNumber, UpdateUserRequest request);

    void deleteUser(String ktpNumber);

    List<UserActivityResponse> getUserActivities();

    void deleteUserProductRelations(Long productId);

    void updateUserProductRelationName(Long productId, String productName);

    List<UserInternalResponse> getUsersByProductId(Long productId);
}
