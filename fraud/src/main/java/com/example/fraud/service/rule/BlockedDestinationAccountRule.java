package com.example.fraud.service.rule;

import com.example.fraud.enums.FraudRuleViolation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Order(2)
public class BlockedDestinationAccountRule implements FraudRule {

    private final Set<String> blockedAccountNumbers;

    public BlockedDestinationAccountRule(
            @Value("${fraud.blocked-destination-accounts:}") String blockedAccounts
    ) {
        this.blockedAccountNumbers = Arrays.stream(blockedAccounts.split(","))
                .map(String::trim)
                .filter(accountNumber -> !accountNumber.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public Optional<FraudRuleViolation> evaluate(FraudRuleContext context) {
        return blockedAccountNumbers.contains(context.destinationAccountNumber())
                ? Optional.of(FraudRuleViolation.DESTINATION_ACCOUNT_BLOCKED)
                : Optional.empty();
    }
}
