package com.example.fraud.service.rule;

import java.math.BigDecimal;

public record FraudRuleContext(
        String sourceAccountNumber,
        String destinationAccountNumber,
        BigDecimal amount,
        long recentSourceTransferCount
) {
}
