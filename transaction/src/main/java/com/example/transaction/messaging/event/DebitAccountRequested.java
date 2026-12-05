package com.example.transaction.messaging.event;

import java.math.BigDecimal;
import java.util.UUID;

public record DebitAccountRequested(
        UUID transferId,
        UUID correlationId,
        UUID operationId,
        String accountNumber,
        BigDecimal amount
) {
}
