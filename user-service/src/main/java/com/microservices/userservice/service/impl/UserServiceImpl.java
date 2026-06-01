package com.microservices.userservice.service.impl;

import com.microservices.userservice.client.ProductClient;
import com.microservices.userservice.dto.request.CreateUserRequest;
import com.microservices.userservice.dto.request.UpdateUserRequest;
import com.microservices.userservice.dto.response.*;
import com.microservices.userservice.entity.User;
import com.microservices.userservice.entity.UserProduct;
import com.microservices.userservice.exception.DuplicateDataException;
import com.microservices.userservice.exception.NotFoundException;
import com.microservices.userservice.kafka.event.UserActivityEvent;
import com.microservices.userservice.kafka.producer.UserKafkaProducer;
import com.microservices.userservice.repository.UserActivityRepository;
import com.microservices.userservice.repository.UserProductRepository;
import com.microservices.userservice.repository.UserRepository;
import com.microservices.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserProductRepository userProductRepository;
    private final UserActivityRepository userActivityRepository;
    private final ProductClient productClient;
    private final UserKafkaProducer kafkaProducer;

    @Override
    public List<UserResponse> getUsers() {
        log.info("START getUsers");

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            log.info("END getUsers count=0");
            return List.of();
        }

        List<Long> userIds = users.stream().map(User::getId).toList();
        Map<Long, List<UserProduct>> productMap = userProductRepository
                .findByUserIdIn(userIds)
                .stream()
                .collect(Collectors.groupingBy(UserProduct::getUserId));

        List<UserResponse> result = users.stream().map(user -> {
            List<UserResponse.ProductInfo> productInfos = productMap
                    .getOrDefault(user.getId(), List.of())
                    .stream()
                    .map(up -> UserResponse.ProductInfo.builder()
                            .productId(up.getProductId())
                            .productName(up.getProductName())
                            .build())
                    .toList();

            return UserResponse.builder()
                    .ktpNumber(user.getKtpNumber())
                    .fullName(user.getFullName())
                    .email(user.getEmail())
                    .phoneNumber(user.getPhoneNumber())
                    .address(user.getAddress())
                    .age(user.getAge())
                    .products(productInfos)
                    .build();
        }).toList();

        log.info("END getUsers count={}", result.size());
        return result;
    }

    @Override
    public UserDetailResponse getUser(String ktpNumber) {
        log.info("START getUser ktpNumber={}", ktpNumber);

        User user = findByKtp(ktpNumber);

        List<Long> productIds = userProductRepository.findByUserId(user.getId())
                .stream()
                .map(UserProduct::getProductId)
                .toList();

        // enrich product details from product-service
        List<ProductResponse> products = productIds.isEmpty()
                ? List.of()
                : productClient.getProductsById(productIds);

        log.info("END getUser ktpNumber={} products={}", ktpNumber, products.size());

        return UserDetailResponse.builder()
                .ktpNumber(user.getKtpNumber())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .address(user.getAddress())
                .age(user.getAge())
                .products(products)
                .build();
    }

    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String trx = generateTrx();
        log.info("START createUser trx={} ktpNumber={}", trx, request.getKtpNumber());

        // 1. cek duplikat KTP
        if (userRepository.existsByKtpNumber(request.getKtpNumber())) {
            log.error("KTP number already exists ktpNumber={}", request.getKtpNumber());
            throw new DuplicateDataException("KTP number already exists: " + request.getKtpNumber());
        }

        // 2. validasi product ids ke product-service
        List<ProductResponse> products = productClient.getProductsById(request.getProductIds());
        if (products.isEmpty()) {
            throw new NotFoundException("No valid products found for the given IDs");
        }

        // 3. simpan user
        User user = User.builder()
                .ktpNumber(request.getKtpNumber())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .age(request.getAge())
                .address(request.getAddress())
                .build();

        User saved = userRepository.save(user);
        log.info("SAVED user id={} ktpNumber={}", saved.getId(), saved.getKtpNumber());

        // 4. simpan user_product
        List<UserProduct> userProducts = products.stream()
                .map(p -> UserProduct.builder()
                        .userId(saved.getId())
                        .productId(p.getId())
                        .productName(p.getProductName())
                        .build())
                .toList();
        userProductRepository.saveAll(userProducts);

        // 5. publish kafka event per product, key = ktpNumber
        for (UserProduct up : userProducts) {
            UserActivityEvent event = UserActivityEvent.builder()
                    .transactionNumber(trx)
                    .userId(saved.getId())
                    .productId(up.getProductId())
                    .action("CREATE_USER")
                    .description("User created: " + saved.getFullName() + ", product: " + up.getProductName())
                    .build();
            kafkaProducer.send(saved.getKtpNumber(), event);
        }

        log.info("END createUser trx={}", trx);

        return buildUserResponse(saved, userProducts);
    }

    @Override
    @Transactional
    public UserResponse updateUser(String ktpNumber, UpdateUserRequest request) {
        String trx = generateTrx();
        log.info("START updateUser trx={} ktpNumber={}", trx, ktpNumber);

        User user = findByKtp(ktpNumber);

        // validasi product ids ke product-service
        List<ProductResponse> products = productClient.getProductsById(request.getProductIds());
        if (products.isEmpty()) {
            throw new NotFoundException("No valid products found for the given IDs");
        }

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setAge(request.getAge());
        user.setAddress(request.getAddress());

        User saved = userRepository.save(user);
        log.info("UPDATED user id={}", saved.getId());

        // replace user_product
        userProductRepository.deleteAll(userProductRepository.findByUserId(saved.getId()));

        List<UserProduct> userProducts = products.stream()
                .map(p -> UserProduct.builder()
                        .userId(saved.getId())
                        .productId(p.getId())
                        .productName(p.getProductName())
                        .build())
                .toList();
        userProductRepository.saveAll(userProducts);

        // publish kafka event per product, key = ktpNumber
        for (UserProduct up : userProducts) {
            UserActivityEvent event = UserActivityEvent.builder()
                    .transactionNumber(trx)
                    .userId(saved.getId())
                    .productId(up.getProductId())
                    .action("UPDATE_USER")
                    .description("User updated: " + saved.getFullName() + ", product: " + up.getProductName())
                    .build();
            kafkaProducer.send(saved.getKtpNumber(), event);
        }

        log.info("END updateUser trx={}", trx);

        return buildUserResponse(saved, userProducts);
    }

    @Override
    @Transactional
    public void deleteUser(String ktpNumber) {
        String trx = generateTrx();
        log.info("START deleteUser trx={} ktpNumber={}", trx, ktpNumber);

        User user = findByKtp(ktpNumber);

        userProductRepository.deleteAll(userProductRepository.findByUserId(user.getId()));
        userRepository.delete(user);
        log.info("DELETED user id={} ktpNumber={}", user.getId(), user.getKtpNumber());

        // publish kafka event, key = ktpNumber
        UserActivityEvent event = UserActivityEvent.builder()
                .transactionNumber(trx)
                .userId(user.getId())
                .action("DELETE_USER")
                .description("User deleted: " + user.getFullName())
                .build();

        kafkaProducer.send(user.getKtpNumber(), event);

        log.info("END deleteUser trx={}", trx);
    }

    @Override
    public List<UserActivityResponse> getUserActivities() {
        log.info("START getUserActivities");
        List<UserActivityResponse> result = userActivityRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(a -> UserActivityResponse.builder()
                        .id(a.getId())
                        .transactionNumber(a.getTransactionNumber())
                        .userId(a.getUserId())
                        .productId(a.getProductId())
                        .action(a.getAction())
                        .description(a.getDescription())
                        .createdAt(a.getCreatedAt())
                        .build())
                .toList();
        log.info("END getUserActivities count={}", result.size());
        return result;
    }

    @Override
    @Transactional
    public void deleteUserProductRelations(Long productId) {
        log.info("START deleteUserProductRelations productId={}", productId);
        userProductRepository.deleteByProductId(productId);
        log.info("END deleteUserProductRelations productId={}", productId);
    }

    @Override
    @Transactional
    public void updateUserProductRelationName(Long productId, String productName) {
        log.info("START updateUserProductRelationName productId={} productName={}", productId, productName);
        userProductRepository.updateProductNameByProductId(productId, productName);
        log.info("END updateUserProductRelationName productId={}", productId);
    }

    @Override
    public List<UserInternalResponse> getUsersByProductId(Long productId) {
        log.info("START getUsersByProductId productId={}", productId);

        List<Long> userIds = userProductRepository.findByProductId(productId)
                .stream()
                .map(UserProduct::getUserId)
                .distinct()
                .toList();

        List<UserInternalResponse> result = userRepository.findAllById(userIds)
                .stream()
                .map(u -> UserInternalResponse.builder()
                        .id(u.getId())
                        .ktpNumber(u.getKtpNumber())
                        .fullName(u.getFullName())
                        .email(u.getEmail())
                        .build())
                .toList();

        log.info("END getUsersByProductId productId={} count={}", productId, result.size());
        return result;
    }

    private User findByKtp(String ktpNumber) {
        return userRepository.findByKtpNumber(ktpNumber)
                .orElseThrow(() -> {
                    log.error("User not found ktpNumber={}", ktpNumber);
                    return new NotFoundException("User not found: " + ktpNumber);
                });
    }

    private UserResponse buildUserResponse(User user, List<UserProduct> userProducts) {
        List<UserResponse.ProductInfo> productInfos = userProducts.stream()
                .map(up -> UserResponse.ProductInfo.builder()
                        .productId(up.getProductId())
                        .productName(up.getProductName())
                        .build())
                .toList();

        return UserResponse.builder()
                .ktpNumber(user.getKtpNumber())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .address(user.getAddress())
                .age(user.getAge())
                .products(productInfos)
                .build();
    }

    private String generateTrx() {
        return "TRX-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
}
