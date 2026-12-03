package com.example.fraud.event;

import java.math.BigDecimal;
import java.util.UUID;

public record FraudAnalysisRequested(
        UUID transferId,
        String sourceAccountNumber,
        String destinationAccountNumber,
        BigDecimal amount
) {
}
