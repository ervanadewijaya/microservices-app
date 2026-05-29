package com.microservices.userservice.util;

import com.microservices.userservice.client.ProductClient;
import com.microservices.userservice.dto.response.ProductResponse;
import com.microservices.userservice.entity.User;
import com.microservices.userservice.entity.UserProduct;
import com.microservices.userservice.repository.UserProductRepository;
import com.microservices.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final UserProductRepository userProductRepository;
    private final ProductClient productClient;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            log.info("SEEDER users table already has data, skipping");
            return;
        }

        log.info("SEEDER seeding initial users...");

        List<ProductResponse> products;
        try {
            products = productClient.getProductsById(List.of(1L, 2L, 3L, 4L, 5L));
        } catch (Exception e) {
            log.warn("SEEDER could not reach product-service, seeding users without products: {}", e.getMessage());
            products = List.of();
        }

        List<User> users = List.of(
                User.builder()
                        .ktpNumber("3173170000000001")
                        .fullName("Budi Santoso")
                        .email("budi@mail.com")
                        .phoneNumber("081234567890")
                        .age(30)
                        .address("Jl. Sudirman No. 1, Jakarta")
                        .build(),
                User.builder()
                        .ktpNumber("3173170000000002")
                        .fullName("Siti Rahayu")
                        .email("siti@mail.com")
                        .phoneNumber("082345678901")
                        .age(25)
                        .address("Jl. Thamrin No. 5, Jakarta")
                        .build(),
                User.builder()
                        .ktpNumber("3173170000000003")
                        .fullName("Ahmad Fauzi")
                        .email("ahmad@mail.com")
                        .phoneNumber("+6281234567891")
                        .age(35)
                        .address("Jl. Gatot Subroto No. 10, Jakarta")
                        .build()
        );

        List<User> savedUsers = userRepository.saveAll(users);
        log.info("SEEDER seeded {} users", savedUsers.size());

        if (!products.isEmpty()) {
            for (int i = 0; i < savedUsers.size(); i++) {
                User user = savedUsers.get(i);
                ProductResponse product = products.get(i % products.size());
                userProductRepository.save(UserProduct.builder()
                        .userId(user.getId())
                        .productId(product.getId())
                        .productName(product.getProductName())
                        .build());
            }
            log.info("SEEDER assigned products to users");
        }
    }
}
