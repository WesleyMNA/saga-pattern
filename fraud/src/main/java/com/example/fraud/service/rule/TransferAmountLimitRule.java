package com.example.fraud.service.rule;

import com.example.fraud.enums.FraudRuleViolation;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@Order(1)
public class TransferAmountLimitRule implements FraudRule {

    private static final BigDecimal MAXIMUM_AMOUNT = new BigDecimal("10000");

    @Override
    public Optional<FraudRuleViolation> evaluate(FraudRuleContext context) {
        return context.amount().compareTo(MAXIMUM_AMOUNT) > 0
                ? Optional.of(FraudRuleViolation.TRANSFER_AMOUNT_EXCEEDED)
                : Optional.empty();
    }
}
