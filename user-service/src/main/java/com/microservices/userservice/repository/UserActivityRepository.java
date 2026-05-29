package com.microservices.userservice.repository;

import com.microservices.userservice.entity.UserActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {

    List<UserActivity> findAllByOrderByCreatedAtDesc();
}
