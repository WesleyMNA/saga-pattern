package com.example.fraud.entity;

import com.example.fraud.enums.FraudStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "fraud_analyses",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_fraud_analyses_transfer_id",
                columnNames = "transfer_id"
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FraudAnalysis {

    public FraudAnalysis(
            UUID transferId,
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount,
            FraudStatus status,
            String reason
    ) {
        this.transferId = transferId;
        this.sourceAccountNumber = sourceAccountNumber;
        this.destinationAccountNumber = destinationAccountNumber;
        this.amount = amount;
        this.status = status;
        this.reason = reason;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "transfer_id", nullable = false, updatable = false)
    private UUID transferId;

    @Column(name = "source_account_number", nullable = false, length = 50, updatable = false)
    private String sourceAccountNumber;

    @Column(name = "destination_account_number", nullable = false, length = 50, updatable = false)
    private String destinationAccountNumber;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4, updatable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FraudStatus status;

    @Column(name = "reason", length = 500)
    private String reason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
