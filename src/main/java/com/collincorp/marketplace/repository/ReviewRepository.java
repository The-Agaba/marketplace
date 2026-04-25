package com.collincorp.marketplace.repository;

import com.collincorp.marketplace.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByPhoneIdAndUserId(Long phoneId, Long userId);
    List<Review> findByPhoneId(Long phoneId);
}