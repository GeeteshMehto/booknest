package com.booknest.wishlist.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class WishlistItemDTO {
    private Long itemId;
    private Long bookId;
    private String bookTitle;
    private BigDecimal bookPrice;
}
