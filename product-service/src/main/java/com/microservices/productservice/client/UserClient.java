package com.microservices.productservice.client;

import com.microservices.productservice.dto.response.UserSummaryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "user-service", url = "${app.user-service-url}")
public interface UserClient {

    @DeleteMapping("/internal/users/product/{productId}")
    void deleteUserProductRelations(@PathVariable("productId") Long productId);

    @PutMapping("/internal/users/product/{productId}/name")
    void updateUserProductRelationName(
            @PathVariable("productId") Long productId,
            @RequestParam("productName") String productName
    );

    @GetMapping("/internal/users/product/{productId}")
    List<UserSummaryResponse> getUsersByProductId(@PathVariable("productId") Long productId);
}
