package com.example.transaction.messaging.event;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record FraudAnalysisCompleted(
        UUID transferId,
        UUID correlationId,
        String status,
        List<String> reasons,
        LocalDateTime analyzedAt
) {
}
