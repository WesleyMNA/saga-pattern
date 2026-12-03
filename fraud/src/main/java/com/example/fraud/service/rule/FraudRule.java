package com.example.fraud.service.rule;

import com.example.fraud.enums.FraudRuleViolation;

import java.util.Optional;

public interface FraudRule {

    Optional<FraudRuleViolation> evaluate(FraudRuleContext context);
}
