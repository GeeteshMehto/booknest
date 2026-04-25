package com.booknest.review.service;

import com.booknest.review.dto.ReviewDTO;
import java.util.List;

public interface ReviewService {
    ReviewDTO addReview(ReviewDTO reviewDTO);
    ReviewDTO updateReview(Long reviewId, ReviewDTO reviewDTO);
    void deleteReview(Long reviewId);
    List<ReviewDTO> getReviewsByBook(Long bookId);
    Double getAverageRating(Long bookId);
}
