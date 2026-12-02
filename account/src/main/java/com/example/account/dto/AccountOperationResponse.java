package com.example.account.dto;

import com.example.account.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountOperationResponse(
        String accountNumber,
        BigDecimal amount,
        TransactionType operationType,
        BigDecimal balance,
        LocalDateTime createdAt
) {
}
