package com.example.transaction.messaging.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record AccountDebitReversalFailed(
        UUID transferId,
        UUID correlationId,
        UUID operationId,
        String reason,
        LocalDateTime failedAt
) {
}
