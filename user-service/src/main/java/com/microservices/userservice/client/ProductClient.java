package com.microservices.userservice.client;

import com.microservices.userservice.dto.response.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "product-service", url = "${app.product-service-url}")
public interface ProductClient {

    @PostMapping("/internal/products/by-ids")
    List<ProductResponse> getProductsById(@RequestBody List<Long> ids);
}
