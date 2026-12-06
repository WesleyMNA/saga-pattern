package com.example.notification.entity;

import com.example.notification.enums.NotificationEventType;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "processed_notifications",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_processed_notification_transfer_result",
                columnNames = {"transfer_id", "event_type"}
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProcessedNotification {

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
    private NotificationEventType eventType;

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

    @Column(name = "processed_at", nullable = false, updatable = false)
    private LocalDateTime processedAt;

    public ProcessedNotification(
            UUID transferId,
            UUID correlationId,
            NotificationEventType eventType,
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount,
            String failureReason,
            LocalDateTime occurredAt,
            LocalDateTime processedAt
    ) {
        this.transferId = transferId;
        this.correlationId = correlationId;
        this.eventType = eventType;
        this.sourceAccountNumber = sourceAccountNumber;
        this.destinationAccountNumber = destinationAccountNumber;
        this.amount = amount;
        this.failureReason = failureReason;
        this.occurredAt = occurredAt;
        this.processedAt = processedAt;
    }
}
