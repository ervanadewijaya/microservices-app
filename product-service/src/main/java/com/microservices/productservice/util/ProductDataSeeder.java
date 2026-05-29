package com.microservices.productservice.util;

import com.microservices.productservice.entity.Product;
import com.microservices.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductDataSeeder implements ApplicationRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (productRepository.count() > 0) {
            log.info("SEEDER products table already has data, skipping");
            return;
        }

        log.info("SEEDER seeding initial product catalog...");

        List<Product> products = List.of(
                Product.builder()
                        .productCode("PRD001")
                        .productName("Laptop Gaming")
                        .description("High-performance gaming laptop with RTX 4060")
                        .price(15_000_000.0)
                        .build(),
                Product.builder()
                        .productCode("PRD002")
                        .productName("Smartphone Android")
                        .description("Flagship Android smartphone 256GB")
                        .price(8_500_000.0)
                        .build(),
                Product.builder()
                        .productCode("PRD003")
                        .productName("Wireless Headphones")
                        .description("Noise-cancelling over-ear headphones")
                        .price(2_200_000.0)
                        .build(),
                Product.builder()
                        .productCode("PRD004")
                        .productName("Mechanical Keyboard")
                        .description("TKL mechanical keyboard with Cherry MX switches")
                        .price(1_350_000.0)
                        .build(),
                Product.builder()
                        .productCode("PRD005")
                        .productName("4K Monitor")
                        .description("27-inch 4K IPS monitor 144Hz")
                        .price(6_800_000.0)
                        .build()
        );

        productRepository.saveAll(products);
        log.info("SEEDER seeded {} products", products.size());
    }
}
