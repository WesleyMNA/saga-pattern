package com.example.fraud.dto;

import com.example.fraud.entity.FraudAnalysis;

public record FraudAnalysisOutcome(
        FraudAnalysis analysis,
        boolean created
) {
}
