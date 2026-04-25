package com.booknest.cart.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartDTO {
    private Long cartId;
    private Long userId;
    private BigDecimal totalPrice;
    private List<CartItemDTO> items;
}
