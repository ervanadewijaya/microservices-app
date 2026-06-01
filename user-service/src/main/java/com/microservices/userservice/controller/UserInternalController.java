package com.microservices.userservice.controller;

import com.microservices.userservice.dto.response.UserInternalResponse;
import com.microservices.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/internal/users")
@RequiredArgsConstructor
public class UserInternalController {

    private final UserService userService;

    @DeleteMapping("/product/{productId}")
    public ResponseEntity<Void> deleteUserProductRelations(@PathVariable Long productId) {
        log.info("INTERNAL DELETE /internal/users/product/{}", productId);
        userService.deleteUserProductRelations(productId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/product/{productId}/name")
    public ResponseEntity<Void> updateProductRelationName(
            @PathVariable Long productId, @RequestParam String productName) {
        log.info("INTERNAL PUT /internal/users/product/{}/name productName={}", productId, productName);
        userService.updateUserProductRelationName(productId, productName);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<UserInternalResponse>> getUsersByProductId(@PathVariable Long productId) {
        log.info("INTERNAL GET /internal/users/product/{}", productId);
        return ResponseEntity.ok(userService.getUsersByProductId(productId));
    }
}
