package com.microservices.userservice.controller;

import com.microservices.userservice.dto.request.CreateUserRequest;
import com.microservices.userservice.dto.request.UpdateUserRequest;
import com.microservices.userservice.dto.response.ApiResponse;
import com.microservices.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getUsers() {
        log.info("API GET /api/users");
        return ResponseEntity.ok(ApiResponse.builder()
                .status(200)
                .message("Success")
                .data(userService.getUsers())
                .build());
    }

    @GetMapping("/{ktpNumber}")
    public ResponseEntity<ApiResponse<?>> getUser(@PathVariable String ktpNumber) {
        log.info("API GET /api/users/{}", ktpNumber);
        return ResponseEntity.ok(ApiResponse.builder()
                .status(200)
                .message("Success")
                .data(userService.getUser(ktpNumber))
                .build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createUser(
            @Valid @RequestBody CreateUserRequest request) {
        log.info("API POST /api/users ktpNumber={}", request.getKtpNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.builder()
                .status(201)
                .message("User created successfully")
                .data(userService.createUser(request))
                .build());
    }

    @PutMapping("/{ktpNumber}")
    public ResponseEntity<ApiResponse<?>> updateUser(
            @PathVariable String ktpNumber,
            @Valid @RequestBody UpdateUserRequest request) {
        log.info("API PUT /api/users/{}", ktpNumber);
        return ResponseEntity.ok(ApiResponse.builder()
                .status(200)
                .message("User updated successfully")
                .data(userService.updateUser(ktpNumber, request))
                .build());
    }

    @DeleteMapping("/{ktpNumber}")
    public ResponseEntity<ApiResponse<?>> deleteUser(@PathVariable String ktpNumber) {
        log.info("API DELETE /api/users/{}", ktpNumber);
        userService.deleteUser(ktpNumber);
        return ResponseEntity.ok(ApiResponse.builder()
                .status(200)
                .message("User deleted successfully")
                .build());
    }

    @GetMapping("/activities")
    public ResponseEntity<ApiResponse<?>> getUserActivities() {
        log.info("API GET /api/users/activities");
        return ResponseEntity.ok(ApiResponse.builder()
                .status(200)
                .message("Success")
                .data(userService.getUserActivities())
                .build());
    }
}
