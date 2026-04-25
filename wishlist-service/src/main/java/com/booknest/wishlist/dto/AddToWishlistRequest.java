package com.booknest.wishlist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class AddToWishlistRequest {
    @NotNull private Long bookId;
    @NotBlank private String bookTitle;
    @NotNull private BigDecimal bookPrice;
}
