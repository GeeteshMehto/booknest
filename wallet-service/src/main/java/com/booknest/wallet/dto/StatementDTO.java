package com.booknest.wallet.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatementDTO {
    private Long statementId;
    private Long walletId;
    private String transactionType;
    private BigDecimal amount;
    private LocalDateTime dateTime;
    private Long orderId;
    private String remarks;
}
