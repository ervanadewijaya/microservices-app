package com.microservices.productservice.service;

import com.microservices.productservice.client.UserClient;
import com.microservices.productservice.dto.request.CreateProductRequest;
import com.microservices.productservice.dto.request.UpdateProductRequest;
import com.microservices.productservice.dto.response.ProductResponse;
import com.microservices.productservice.dto.response.UserSummaryResponse;
import com.microservices.productservice.entity.Product;
import com.microservices.productservice.exception.DuplicateDataException;
import com.microservices.productservice.exception.NotFoundException;
import com.microservices.productservice.kafka.producer.ProductKafkaProducer;
import com.microservices.productservice.repository.ProductActivityRepository;
import com.microservices.productservice.repository.ProductRepository;
import com.microservices.productservice.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private ProductActivityRepository productActivityRepository;
    @Mock private ProductKafkaProducer kafkaProducer;
    @Mock private UserClient userClient;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id(1L)
                .productCode("PRD001")
                .productName("Laptop Gaming")
                .description("Gaming laptop")
                .price(15_000_000.0)
                .build();
    }

    // ─────────────────────────────────────────────────────────────────────
    // CREATE PRODUCT
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("createProduct – success")
    void createProduct_success() {
        CreateProductRequest request = new CreateProductRequest();
        request.setProductCode("PRD001");
        request.setProductName("Laptop Gaming");
        request.setDescription("Gaming laptop");
        request.setPrice(15_000_000.0);

        when(productRepository.existsByProductCode("PRD001")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        ProductResponse result = productService.createProduct(request);

        assertThat(result).isNotNull();
        assertThat(result.getProductCode()).isEqualTo("PRD001");
        assertThat(result.getProductName()).isEqualTo("Laptop Gaming");
        verify(kafkaProducer).send(eq("PRD001"), any());
    }

    @Test
    @DisplayName("createProduct – duplicate code throws DuplicateDataException")
    void createProduct_duplicateCode_throwsException() {
        CreateProductRequest request = new CreateProductRequest();
        request.setProductCode("PRD001");

        when(productRepository.existsByProductCode("PRD001")).thenReturn(true);

        assertThatThrownBy(() -> productService.createProduct(request))
                .isInstanceOf(DuplicateDataException.class)
                .hasMessageContaining("Product code already exists");

        verify(productRepository, never()).save(any());
        verify(kafkaProducer, never()).send(any(), any());
    }

    // ─────────────────────────────────────────────────────────────────────
    // GET PRODUCT
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getProductById – returns product")
    void getProductById_success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        ProductResponse result = productService.getProductById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getProductCode()).isEqualTo("PRD001");
    }

    @Test
    @DisplayName("getProductById – not found throws NotFoundException")
    void getProductById_notFound_throwsException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    // ─────────────────────────────────────────────────────────────────────
    // UPDATE PRODUCT
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateProduct – success")
    void updateProduct_success() {
        UpdateProductRequest request = new UpdateProductRequest();
        request.setProductName("Laptop Gaming Pro");
        request.setDescription("Updated description");
        request.setPrice(18_000_000.0);

        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        ProductResponse result = productService.updateProduct(1L, request);

        assertThat(result).isNotNull();
        verify(kafkaProducer).send(eq("PRD001"), any());
    }

    // ─────────────────────────────────────────────────────────────────────
    // DELETE PRODUCT
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteProduct – calls user-service, deletes, publishes event")
    void deleteProduct_success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        doNothing().when(userClient).deleteUserProductRelations(1L);

        productService.deleteProduct(1L);

        verify(userClient).deleteUserProductRelations(1L);
        verify(productRepository).delete(sampleProduct);
        verify(kafkaProducer).send(eq("PRD001"), any());
    }

    @Test
    @DisplayName("deleteProduct – not found throws NotFoundException")
    void deleteProduct_notFound_throwsException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.deleteProduct(99L))
                .isInstanceOf(NotFoundException.class);

        verify(userClient, never()).deleteUserProductRelations(any());
        verify(productRepository, never()).delete(any());
    }

    // ─────────────────────────────────────────────────────────────────────
    // GET USERS BY PRODUCT
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getUsersByProductId – returns users from user-service")
    void getUsersByProductId_success() {
        UserSummaryResponse user = UserSummaryResponse.builder()
                .id(1L)
                .ktpNumber("3173170000000001")
                .fullName("Budi Santoso")
                .email("budi@mail.com")
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(userClient.getUsersByProductId(1L)).thenReturn(List.of(user));

        List<UserSummaryResponse> result = productService.getUsersByProductId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getKtpNumber()).isEqualTo("3173170000000001");
    }
}
