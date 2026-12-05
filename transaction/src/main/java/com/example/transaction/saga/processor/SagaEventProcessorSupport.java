package com.example.transaction.saga.processor;

import com.example.transaction.entity.TransferSaga;
import com.example.transaction.exception.BankTransferNotFoundException;
import com.example.transaction.exception.InvalidBankTransferException;
import com.example.transaction.repository.TransferSagaRepository;
import com.example.transaction.saga.SagaStatus;
import com.example.transaction.saga.SagaStep;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Slf4j
abstract class SagaEventProcessorSupport {

    private final TransferSagaRepository transferSagaRepository;

    protected SagaEventProcessorSupport(TransferSagaRepository transferSagaRepository) {
        this.transferSagaRepository = transferSagaRepository;
    }

    protected Optional<TransferSaga> findCurrentSaga(
            UUID transferId,
            UUID correlationId,
            UUID operationId,
            SagaStatus expectedStatus,
            SagaStep expectedStep,
            Function<TransferSaga, UUID> expectedOperationId
    ) {
        if (operationId == null) {
            throw new InvalidBankTransferException("operationId is required");
        }
        return findCurrentSaga(
                transferId,
                correlationId,
                operationId,
                expectedStatus,
                expectedStep,
                expectedOperationId,
                true
        );
    }

    protected Optional<TransferSaga> findCurrentSaga(
            UUID transferId,
            UUID correlationId,
            SagaStatus expectedStatus,
            SagaStep expectedStep
    ) {
        return findCurrentSaga(transferId, correlationId, null, expectedStatus, expectedStep, null, false);
    }

    private Optional<TransferSaga> findCurrentSaga(
            UUID transferId,
            UUID correlationId,
            UUID operationId,
            SagaStatus expectedStatus,
            SagaStep expectedStep,
            Function<TransferSaga, UUID> expectedOperationId,
            boolean validateOperationId
    ) {
        if (transferId == null) {
            throw new InvalidBankTransferException("transferId is required");
        }
        if (correlationId == null) {
            throw new InvalidBankTransferException("correlationId is required");
        }

        TransferSaga saga = transferSagaRepository.findByTransferIdForUpdate(transferId)
                .orElseThrow(() -> new BankTransferNotFoundException(transferId));
        if (saga.getTransfer() == null || !transferId.equals(saga.getTransfer().getId())) {
            throw new IllegalStateException("Saga transfer association is invalid for transferId: " + transferId);
        }

        if (!correlationId.equals(saga.getCorrelationId())) {
            log.info(
                    "Ignoring saga event with stale correlation transferId={} correlationId={}",
                    transferId,
                    correlationId
            );
            return Optional.empty();
        }

        if (validateOperationId && !operationId.equals(expectedOperationId.apply(saga))) {
            log.info(
                    "Ignoring account event with stale operation identifier transferId={} correlationId={} "
                            + "operationId={}",
                    transferId,
                    correlationId,
                    operationId
            );
            return Optional.empty();
        }

        if (saga.getStatus() != expectedStatus || saga.getCurrentStep() != expectedStep) {
            log.info(
                    "Ignoring duplicate or out-of-order saga event transferId={} correlationId={} "
                            + "operationId={} status={} step={}",
                    transferId,
                    correlationId,
                    operationId,
                    saga.getStatus(),
                    saga.getCurrentStep()
            );
            return Optional.empty();
        }

        return Optional.of(saga);
    }

    protected void afterCommit(Runnable action) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("Saga command must be scheduled within a transaction");
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                action.run();
            }
        });
    }

    protected String requiredFailureReason(String reason, String fallback) {
        String normalized = reason == null || reason.isBlank() ? fallback : reason.trim();
        if (normalized.length() > 500) {
            throw new InvalidBankTransferException("Failure reason must not exceed 500 characters");
        }
        return normalized;
    }

    protected String appendFailureReason(String existingReason, String newReason) {
        String combined = existingReason == null || existingReason.isBlank()
                ? newReason
                : existingReason + "; " + newReason;
        if (combined.length() > 500) {
            throw new InvalidBankTransferException("Failure reason must not exceed 500 characters");
        }
        return combined;
    }
}
