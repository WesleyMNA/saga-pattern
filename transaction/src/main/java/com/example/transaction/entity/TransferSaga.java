package com.example.transaction.entity;

import com.example.transaction.saga.SagaStatus;
import com.example.transaction.saga.SagaStep;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transfer_sagas")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TransferSaga {

    public TransferSaga(BankTransfer transfer, SagaStep currentStep, SagaStatus status) {
        this.transfer = transfer;
        this.currentStep = currentStep;
        this.status = status;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transfer_id", nullable = false, unique = true)
    private BankTransfer transfer;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_step", nullable = false, length = 30)
    private SagaStep currentStep;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private SagaStatus status;

    @Column(name = "correlation_id", nullable = false, updatable = false)
    private UUID correlationId;

    @Column(name = "debit_operation_id", nullable = false, updatable = false)
    private UUID debitOperationId;

    @Column(name = "credit_operation_id", nullable = false, updatable = false)
    private UUID creditOperationId;

    @Column(name = "debit_reversal_operation_id", nullable = false, updatable = false)
    private UUID debitReversalOperationId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void initializeCommandIdentifiers() {
        if (correlationId == null) {
            correlationId = UUID.randomUUID();
        }
        if (debitOperationId == null) {
            debitOperationId = UUID.randomUUID();
        }
        if (creditOperationId == null) {
            creditOperationId = UUID.randomUUID();
        }
        if (debitReversalOperationId == null) {
            debitReversalOperationId = UUID.randomUUID();
        }
    }
}
