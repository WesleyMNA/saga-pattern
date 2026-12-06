package com.example.transaction.messaging.producer;

import com.example.transaction.enums.NotificationOutboxEventType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimedNotificationEvent(
        UUID id,
        UUID transferId,
        UUID correlationId,
        NotificationOutboxEventType eventType,
        String sourceAccountNumber,
        String destinationAccountNumber,
        BigDecimal amount,
        String failureReason,
        LocalDateTime occurredAt,
        int attempts
) {
}
