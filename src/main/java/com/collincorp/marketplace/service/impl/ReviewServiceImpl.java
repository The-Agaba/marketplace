package com.collincorp.marketplace.service.impl;

import com.collincorp.marketplace.dto.request.ReviewDto;
import com.collincorp.marketplace.entity.*;
import com.collincorp.marketplace.repository.*;
import com.collincorp.marketplace.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final PhoneRepository phoneRepository;
    private final UserRepository userRepository;


    @Override
    @Transactional
    public ReviewDto addReview(Long phoneId, ReviewDto dto, String userEmail) {

        // get user
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found with email:" + userEmail));

        //get phone
        Phone phone = phoneRepository.findById(phoneId)
                .orElseThrow(() -> new RuntimeException("Phone not found with id:" + phoneId));

        //preventing duplicate review
        if (reviewRepository.existsByPhoneIdAndUserId(phoneId, user.getId())) {
            throw new RuntimeException("You have already reviewed this phone");
        }

        //Create review
        Review review = Review.builder()
                .rating(dto.getRating())
                .comment(dto.getComment())
                .createdAt(LocalDateTime.now())
                .phone(phone)
                .user(user)
                .build();

        Review saved = reviewRepository.save(review);

        syncPhoneReviewStats(phone);

        //Returning  DTO
        return ReviewDto.builder()
                .id(saved.getId())
                .rating(saved.getRating())
                .comment(saved.getComment())
                .username(user.getName())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewDto> getReviewsByPhone(Long phoneId) {
        return reviewRepository.findByPhoneId(phoneId)
                .stream()
                .map(r -> ReviewDto.builder()
                        .id(r.getId())
                        .rating(r.getRating())
                        .comment(r.getComment())
                        .username(r.getUser().getName())
                        .createdAt(r.getCreatedAt())
                        .build())
                .toList();
    }

    private void syncPhoneReviewStats(Phone phone) {
        List<Review> reviews = reviewRepository.findByPhoneId(phone.getId());
        double averageRating = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);

        phone.setAverageRating(averageRating);
        phone.setReviewCount(reviews.size());
        phoneRepository.save(phone);
    }
}
