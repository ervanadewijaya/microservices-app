package com.microservices.productservice.service.impl;

import com.microservices.productservice.client.UserClient;
import com.microservices.productservice.dto.request.CreateProductRequest;
import com.microservices.productservice.dto.request.UpdateProductRequest;
import com.microservices.productservice.dto.response.ProductActivityResponse;
import com.microservices.productservice.dto.response.ProductResponse;
import com.microservices.productservice.dto.response.UserSummaryResponse;
import com.microservices.productservice.entity.Product;
import com.microservices.productservice.exception.DuplicateDataException;
import com.microservices.productservice.exception.NotFoundException;
import com.microservices.productservice.kafka.event.ProductActivityEvent;
import com.microservices.productservice.kafka.producer.ProductKafkaProducer;
import com.microservices.productservice.repository.ProductActivityRepository;
import com.microservices.productservice.repository.ProductRepository;
import com.microservices.productservice.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductActivityRepository productActivityRepository;
    private final ProductKafkaProducer kafkaProducer;
    private final UserClient userClient;

    @Override
    public List<ProductResponse> getAllProducts() {
        log.info("START getAllProducts");
        List<ProductResponse> result = productRepository.findAll().stream().map(this::toResponse).toList();
        log.info("END getAllProducts count={}", result.size());
        return result;
    }

    @Override
    public ProductResponse getProductById(Long id) {
        log.info("START getProductById id={}", id);
        Product product = findById(id);
        log.info("END getProductById id={}", id);
        return toResponse(product);
    }

    @Override
    public List<ProductResponse> getProductsByIds(List<Long> ids) {
        log.info("START getProductsByIds ids={}", ids);
        List<ProductResponse> result = productRepository.findAllById(ids).stream().map(this::toResponse).toList();
        log.info("END getProductsByIds found={}", result.size());
        return result;
    }

    @Override
    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        String trx = generateTrx();
        log.info("START createProduct trx={} productCode={}", trx, request.getProductCode());

        if (productRepository.existsByProductCode(request.getProductCode())) {
            log.error("Product code already exists productCode={}", request.getProductCode());
            throw new DuplicateDataException("Product code already exists: " + request.getProductCode());
        }

        Product product = Product.builder()
                .productCode(request.getProductCode())
                .productName(request.getProductName())
                .description(request.getDescription())
                .price(request.getPrice())
                .build();

        Product saved = productRepository.save(product);
        log.info("SAVED product id={} productCode={}", saved.getId(), saved.getProductCode());

        // publish kafka event, key = productCode
        kafkaProducer.send(saved.getProductCode(), ProductActivityEvent.builder()
                .transactionNumber(trx)
                .productId(saved.getId())
                .action("CREATE_PRODUCT")
                .description("Product created: " + saved.getProductName())
                .build());

        log.info("END createProduct trx={}", trx);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
        String trx = generateTrx();
        log.info("START updateProduct trx={} id={}", trx, id);

        Product product = findById(id);
        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());

        Product saved = productRepository.save(product);
        log.info("UPDATED product id={}", saved.getId());

        // sync product name to user-service
        log.info("CALL user-service update user_product name productId={}", id);
        userClient.updateUserProductRelationName(id, saved.getProductName());

        // publish kafka event, key = productCode
        kafkaProducer.send(saved.getProductCode(), ProductActivityEvent.builder()
                .transactionNumber(trx)
                .productId(saved.getId())
                .action("UPDATE_PRODUCT")
                .description("Product updated: " + saved.getProductName())
                .build());

        log.info("END updateProduct trx={}", trx);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        String trx = generateTrx();
        log.info("START deleteProduct trx={} id={}", trx, id);

        Product product = findById(id);

        // 1. hapus relasi user_product di user-service via REST
        log.info("CALL user-service remove user_product productId={}", id);
        userClient.deleteUserProductRelations(id);

        // 2. hapus product
        productRepository.delete(product);
        log.info("DELETED product id={} productCode={}", id, product.getProductCode());

        // 3. publish kafka event, key = productCode
        kafkaProducer.send(product.getProductCode(), ProductActivityEvent.builder()
                .transactionNumber(trx)
                .productId(id)
                .action("DELETE_PRODUCT")
                .description("Product deleted: " + product.getProductName())
                .build());

        log.info("END deleteProduct trx={}", trx);
    }

    @Override
    public List<UserSummaryResponse> getUsersByProductId(Long id) {
        log.info("START getUsersByProductId id={}", id);
        findById(id);
        List<UserSummaryResponse> users = userClient.getUsersByProductId(id);
        log.info("END getUsersByProductId id={} count={}", id, users.size());
        return users;
    }

    @Override
    public List<ProductActivityResponse> getProductActivities() {
        log.info("START getProductActivities");
        List<ProductActivityResponse> result = productActivityRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(a -> ProductActivityResponse.builder()
                        .id(a.getId())
                        .transactionNumber(a.getTransactionNumber())
                        .productId(a.getProductId())
                        .userId(a.getUserId())
                        .action(a.getAction())
                        .description(a.getDescription())
                        .createdAt(a.getCreatedAt())
                        .build())
                .toList();
        log.info("END getProductActivities count={}", result.size());
        return result;
    }

    private Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found with id: " + id));
    }

    private ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .productCode(product.getProductCode())
                .productName(product.getProductName())
                .description(product.getDescription())
                .price(product.getPrice())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    private String generateTrx() {
        return "TRX-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
}
