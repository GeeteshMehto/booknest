package com.booknest.cart.dto;

import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemDTO {
    private Long itemId;
    private Long bookId;
    private String bookTitle;
    private BigDecimal price;
    private Integer quantity;
}
