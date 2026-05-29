package com.microservices.productservice.controller;

import com.microservices.productservice.dto.request.CreateProductRequest;
import com.microservices.productservice.dto.request.UpdateProductRequest;
import com.microservices.productservice.dto.response.ApiResponse;
import com.microservices.productservice.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllProducts() {
        log.info("API GET /api/products");
        return ResponseEntity.ok(ApiResponse.builder()
                .status(200).message("Success")
                .data(productService.getAllProducts()).build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getProductById(@PathVariable Long id) {
        log.info("API GET /api/products/{}", id);
        return ResponseEntity.ok(ApiResponse.builder()
                .status(200).message("Success")
                .data(productService.getProductById(id)).build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createProduct(@Valid @RequestBody CreateProductRequest request) {
        log.info("API POST /api/products productCode={}", request.getProductCode());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.builder()
                .status(201).message("Product created successfully")
                .data(productService.createProduct(request)).build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateProduct(
            @PathVariable Long id, @Valid @RequestBody UpdateProductRequest request) {
        log.info("API PUT /api/products/{}", id);
        return ResponseEntity.ok(ApiResponse.builder()
                .status(200).message("Product updated successfully")
                .data(productService.updateProduct(id, request)).build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteProduct(@PathVariable Long id) {
        log.info("API DELETE /api/products/{}", id);
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.builder()
                .status(200).message("Product deleted successfully").build());
    }

    @GetMapping("/{id}/users")
    public ResponseEntity<ApiResponse<?>> getProductUsers(@PathVariable Long id) {
        log.info("API GET /api/products/{}/users", id);
        return ResponseEntity.ok(ApiResponse.builder()
                .status(200).message("Success")
                .data(productService.getUsersByProductId(id)).build());
    }

    @GetMapping("/activities")
    public ResponseEntity<ApiResponse<?>> getProductActivities() {
        log.info("API GET /api/products/activities");
        return ResponseEntity.ok(ApiResponse.builder()
                .status(200).message("Success")
                .data(productService.getProductActivities()).build());
    }
}
