package com.microservices.productservice.controller;

import com.microservices.productservice.dto.response.ProductResponse;
import com.microservices.productservice.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/internal/products")
@RequiredArgsConstructor
public class InternalProductController {

    private final ProductService productService;

    @PostMapping("/by-ids")
    public List<ProductResponse> getProductsByIds(@RequestBody List<Long> ids) {
        log.info("INTERNAL getProductsByIds ids={}", ids);
        return productService.getProductsByIds(ids);
    }
}
