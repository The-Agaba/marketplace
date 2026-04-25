package com.collincorp.marketplace.controller;

import com.collincorp.marketplace.dto.request.ReviewDto;
import com.collincorp.marketplace.dto.response.ApiResponse;
import com.collincorp.marketplace.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // ADD REVIEW
    @PostMapping("/{phoneId}")
    public ApiResponse<ReviewDto> addReview(
            @PathVariable Long phoneId,
            @Valid @RequestBody ReviewDto dto,
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }

        String email = authentication.getName();

        ReviewDto review = reviewService.addReview(phoneId, dto, email);

        return ApiResponse.<ReviewDto>builder()
                .success(true)
                .message("Review added successfully")
                .data(review)
                .build();
    }

    // GET REVIEWS
    @GetMapping("/{phoneId}")
    public ApiResponse<List<ReviewDto>> getReviews(@PathVariable Long phoneId) {

        return ApiResponse.<List<ReviewDto>>builder()
                .success(true)
                .message("Reviews fetched successfully")
                .data(reviewService.getReviewsByPhone(phoneId))
                .build();
    }
}