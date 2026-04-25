package com.booknest.wallet.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class AddMoneyRequest {
    @NotNull @DecimalMin("0.01")
    private BigDecimal amount;
    private String remarks;
}
