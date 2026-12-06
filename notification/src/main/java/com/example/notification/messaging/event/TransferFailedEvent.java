package com.example.notification.messaging.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransferFailedEvent(
        UUID transferId,
        UUID correlationId,
        String sourceAccountNumber,
        String destinationAccountNumber,
        BigDecimal amount,
        String failureReason,
        LocalDateTime occurredAt
) {
}
