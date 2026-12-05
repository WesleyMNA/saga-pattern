package com.example.transaction.messaging.event;

import java.math.BigDecimal;
import java.util.UUID;

public record ReverseDebitRequested(
        UUID transferId,
        UUID correlationId,
        UUID operationId,
        String accountNumber,
        BigDecimal amount
) {
}
