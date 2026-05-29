package com.microservices.productservice.repository;

import com.microservices.productservice.entity.ProductActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductActivityRepository extends JpaRepository<ProductActivity, Long> {

    List<ProductActivity> findAllByOrderByCreatedAtDesc();
}
