package com.example.transaction.messaging.event;

import java.math.BigDecimal;
import java.util.UUID;

public record FraudAnalysisRequested(
        UUID transferId,
        UUID correlationId,
        String sourceAccountNumber,
        String destinationAccountNumber,
        BigDecimal amount
) {
}
