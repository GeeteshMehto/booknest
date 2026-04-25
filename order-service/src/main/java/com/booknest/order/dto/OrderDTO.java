package com.booknest.order.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {
    private Long orderId;
    private Long userId;
    private LocalDateTime orderDate;
    private BigDecimal amountPaid;
    private String modeOfPayment;
    private String orderStatus;
    private Integer quantity;
    private String orderItems;
    private AddressDTO shippingAddress;
}
