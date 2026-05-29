package com.microservices.userservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_product")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "product_name")
    private String productName;
}
