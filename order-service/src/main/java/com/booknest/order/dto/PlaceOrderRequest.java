package com.booknest.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PlaceOrderRequest {
    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Payment mode is required (COD or WALLET)")
    private String modeOfPayment;

    @Valid
    @NotNull(message = "Shipping address is required")
    private AddressDTO shippingAddress;
}
