package com.booknest.review.service;

import com.booknest.review.dto.ReviewDTO;
import com.booknest.review.entity.Review;
import com.booknest.review.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final RestTemplate restTemplate;

    @Value("${service.order-url}")
    private String orderServiceUrl;

    @Value("${service.book-url}")
    private String bookServiceUrl;

    @Override
    @Transactional
    public ReviewDTO addReview(ReviewDTO dto) {
        // Verify purchase
        boolean verified = false;
        try {
            Map response = restTemplate.getForObject(
                    orderServiceUrl + "/orders/check-purchase?userId=" + dto.getUserId() + "&bookId=" + dto.getBookId(),
                    Map.class);
            verified = response != null && Boolean.TRUE.equals(response.get("purchased"));
        } catch (Exception e) {
            log.warn("Could not verify purchase: {}", e.getMessage());
        }

        Review review = Review.builder()
                .bookId(dto.getBookId())
                .userId(dto.getUserId())
                .rating(dto.getRating())
                .comment(dto.getComment())
                .verified(verified)
                .build();
        review = reviewRepository.save(review);

        // Update book rating
        updateBookRating(dto.getBookId());

        return toDTO(review);
    }

    @Override
    @Transactional
    public ReviewDTO updateReview(Long reviewId, ReviewDTO dto) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found: " + reviewId));

        review.setRating(dto.getRating());
        review.setComment(dto.getComment());
        review = reviewRepository.save(review);

        updateBookRating(review.getBookId());
        return toDTO(review);
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found: " + reviewId));
        Long bookId = review.getBookId();
        reviewRepository.deleteById(reviewId);
        updateBookRating(bookId);
    }

    @Override
    public List<ReviewDTO> getReviewsByBook(Long bookId) {
        return reviewRepository.findByBookIdOrderByReviewDateDesc(bookId).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public Double getAverageRating(Long bookId) {
        Double avg = reviewRepository.getAverageRatingByBookId(bookId);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    private void updateBookRating(Long bookId) {
        try {
            Double avgRating = getAverageRating(bookId);
            restTemplate.put(bookServiceUrl + "/books/" + bookId + "/rating?rating=" + avgRating, null);
        } catch (Exception e) {
            log.error("Failed to update book rating: {}", e.getMessage());
        }
    }

    private ReviewDTO toDTO(Review review) {
        return ReviewDTO.builder()
                .reviewId(review.getReviewId())
                .bookId(review.getBookId())
                .userId(review.getUserId())
                .rating(review.getRating())
                .comment(review.getComment())
                .reviewDate(review.getReviewDate())
                .verified(review.getVerified())
                .build();
    }
}
