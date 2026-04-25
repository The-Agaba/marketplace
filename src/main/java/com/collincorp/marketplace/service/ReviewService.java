package com.collincorp.marketplace.service;

import com.collincorp.marketplace.dto.request.ReviewDto;

import java.util.List;

public interface ReviewService {

    ReviewDto addReview(Long phoneId, ReviewDto dto, String userEmail);

    List<ReviewDto> getReviewsByPhone(Long phoneId);
}