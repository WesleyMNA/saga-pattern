package com.example.fraud.service.rule;

import com.example.fraud.enums.FraudRuleViolation;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

import java.util.Optional;

@Component
@Order(3)
public class TransferFrequencyRule implements FraudRule {

    private static final long MAXIMUM_TRANSFERS_PER_WINDOW = 5;

    @Override
    public Optional<FraudRuleViolation> evaluate(FraudRuleContext context) {
        return context.recentSourceTransferCount() >= MAXIMUM_TRANSFERS_PER_WINDOW
                ? Optional.of(FraudRuleViolation.TRANSFER_FREQUENCY_EXCEEDED)
                : Optional.empty();
    }
}
