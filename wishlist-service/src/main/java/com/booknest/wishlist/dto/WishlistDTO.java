package com.booknest.wishlist.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class WishlistDTO {
    private Long wishlistId;
    private Long userId;
    private LocalDateTime createdAt;
    private List<WishlistItemDTO> items;
}
