package com.example.transaction.entity;

import com.example.transaction.enums.NotificationOutboxEventType;
import com.example.transaction.messaging.event.TransferCompletedEvent;
import com.example.transaction.messaging.event.TransferFailedEvent;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "notification_outbox",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_notification_outbox_transfer_type",
                columnNames = {"transfer_id", "event_type"}
        )
)
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationOutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "transfer_id", nullable = false, updatable = false)
    private UUID transferId;

    @Column(name = "correlation_id", nullable = false, updatable = false)
    private UUID correlationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30, updatable = false)
    private NotificationOutboxEventType eventType;

    @Column(name = "source_account_number", nullable = false, length = 50, updatable = false)
    private String sourceAccountNumber;

    @Column(name = "destination_account_number", nullable = false, length = 50, updatable = false)
    private String destinationAccountNumber;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4, updatable = false)
    private BigDecimal amount;

    @Column(name = "failure_reason", length = 500, updatable = false)
    private String failureReason;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private LocalDateTime occurredAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "next_attempt_at", nullable = false)
    private LocalDateTime nextAttemptAt;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "attempts", nullable = false)
    private int attempts;

    @Column(name = "last_error", length = 2000)
    private String lastError;

    public static NotificationOutboxEvent completed(TransferCompletedEvent event, LocalDateTime createdAt) {
        return create(
                event.transferId(),
                event.correlationId(),
                NotificationOutboxEventType.TRANSFER_COMPLETED,
                event.sourceAccountNumber(),
                event.destinationAccountNumber(),
                event.amount(),
                null,
                event.occurredAt(),
                createdAt
        );
    }

    public static NotificationOutboxEvent failed(TransferFailedEvent event, LocalDateTime createdAt) {
        return create(
                event.transferId(),
                event.correlationId(),
                NotificationOutboxEventType.TRANSFER_FAILED,
                event.sourceAccountNumber(),
                event.destinationAccountNumber(),
                event.amount(),
                event.failureReason(),
                event.occurredAt(),
                createdAt
        );
    }

    private static NotificationOutboxEvent create(
            UUID transferId,
            UUID correlationId,
            NotificationOutboxEventType eventType,
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount,
            String failureReason,
            LocalDateTime occurredAt,
            LocalDateTime createdAt
    ) {
        NotificationOutboxEvent outboxEvent = new NotificationOutboxEvent();
        outboxEvent.transferId = transferId;
        outboxEvent.correlationId = correlationId;
        outboxEvent.eventType = eventType;
        outboxEvent.sourceAccountNumber = sourceAccountNumber;
        outboxEvent.destinationAccountNumber = destinationAccountNumber;
        outboxEvent.amount = amount;
        outboxEvent.failureReason = failureReason;
        outboxEvent.occurredAt = occurredAt;
        outboxEvent.createdAt = createdAt;
        outboxEvent.nextAttemptAt = createdAt;
        outboxEvent.attempts = 0;
        return outboxEvent;
    }

    public TransferCompletedEvent toTransferCompletedEvent() {
        return new TransferCompletedEvent(
                transferId, correlationId, sourceAccountNumber, destinationAccountNumber, amount, occurredAt
        );
    }

    public TransferFailedEvent toTransferFailedEvent() {
        return new TransferFailedEvent(
                transferId,
                correlationId,
                sourceAccountNumber,
                destinationAccountNumber,
                amount,
                failureReason,
                occurredAt
        );
    }
}
