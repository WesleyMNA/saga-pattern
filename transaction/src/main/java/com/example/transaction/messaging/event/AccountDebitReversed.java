package com.example.transaction.messaging.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record AccountDebitReversed(
        UUID transferId,
        UUID correlationId,
        UUID operationId,
        String accountNumber,
        BigDecimal amount,
        LocalDateTime processedAt
) {
}
