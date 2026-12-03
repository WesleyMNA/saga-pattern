package com.example.fraud.event;

import com.example.fraud.enums.FraudStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record FraudAnalysisCompleted(
        UUID transferId,
        FraudStatus status,
        List<String> reasons,
        LocalDateTime analyzedAt
) {
}
