package com.example.notification.messaging.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransferCompletedEvent(
        UUID transferId,
        UUID correlationId,
        String sourceAccountNumber,
        String destinationAccountNumber,
        BigDecimal amount,
        LocalDateTime occurredAt
) {
}
