package com.booknest.cart.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class AddToCartRequest {
    @NotNull(message = "Book ID is required")
    private Long bookId;

    @NotBlank(message = "Book title is required")
    private String bookTitle;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01")
    private BigDecimal price;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
}
