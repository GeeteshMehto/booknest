package com.booknest.wallet.dto;

import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletDTO {
    private Long walletId;
    private Long userId;
    private BigDecimal currentBalance;
}
