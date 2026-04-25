package com.booknest.review.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewDTO {
    private Long reviewId;

    @NotNull(message = "Book ID is required")
    private Long bookId;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull @Min(1) @Max(5)
    private Integer rating;

    private String comment;
    private LocalDateTime reviewDate;
    private Boolean verified;
}
