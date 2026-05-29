package com.microservices.userservice.repository;

import com.microservices.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByKtpNumber(String ktpNumber);

    boolean existsByKtpNumber(String ktpNumber);

    boolean existsByKtpNumberAndIdNot(String ktpNumber, Long id);
}
