package com.microservices.userservice.repository;

import com.microservices.userservice.entity.UserProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserProductRepository extends JpaRepository<UserProduct, Long> {

    List<UserProduct> findByUserId(Long userId);

    void deleteByProductId(Long productId);

    List<UserProduct> findByProductId(Long productId);

    @Modifying
    @Query("UPDATE UserProduct up SET up.productName = :productName WHERE up.productId = :productId")
    void updateProductNameByProductId(Long productId, String productName);

    List<UserProduct> findByUserIdIn(List<Long> userIds);
}
