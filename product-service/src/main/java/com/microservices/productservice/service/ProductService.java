package com.microservices.productservice.service;

import com.microservices.productservice.dto.request.CreateProductRequest;
import com.microservices.productservice.dto.request.UpdateProductRequest;
import com.microservices.productservice.dto.response.ProductActivityResponse;
import com.microservices.productservice.dto.response.ProductResponse;
import com.microservices.productservice.dto.response.UserSummaryResponse;

import java.util.List;

public interface ProductService {

    List<ProductResponse> getAllProducts();

    ProductResponse getProductById(Long id);

    List<ProductResponse> getProductsByIds(List<Long> ids);

    ProductResponse createProduct(CreateProductRequest request);

    ProductResponse updateProduct(Long id, UpdateProductRequest request);

    void deleteProduct(Long id);

    List<UserSummaryResponse> getUsersByProductId(Long id);

    List<ProductActivityResponse> getProductActivities();
}
