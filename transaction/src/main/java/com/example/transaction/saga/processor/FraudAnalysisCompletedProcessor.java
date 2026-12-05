package com.example.transaction.saga.processor;

import com.example.transaction.entity.TransferSaga;
import com.example.transaction.exception.BankTransferNotFoundException;
import com.example.transaction.exception.InvalidBankTransferException;
import com.example.transaction.messaging.event.FraudAnalysisCompleted;
import com.example.transaction.repository.TransferSagaRepository;
import com.example.transaction.saga.SagaCommandProducer;
import com.example.transaction.saga.SagaEventProcessor;
import com.example.transaction.saga.SagaStatus;
import com.example.transaction.saga.SagaStep;
import com.example.transaction.service.BankTransferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class FraudAnalysisCompletedProcessor implements SagaEventProcessor<FraudAnalysisCompleted> {

    private static final String APPROVED = "APPROVED";
    private static final String REJECTED = "REJECTED";
    private static final int MAX_FAILURE_REASON_LENGTH = 500;

    private final TransferSagaRepository transferSagaRepository;
    private final BankTransferService bankTransferService;
    private final SagaCommandProducer sagaCommandProducer;

    @Override
    public Class<FraudAnalysisCompleted> eventType() {
        return FraudAnalysisCompleted.class;
    }

    @Override
    @Transactional
    public void process(FraudAnalysisCompleted event) {
        validateEvent(event);

        TransferSaga saga = transferSagaRepository.findByTransferIdForUpdate(event.transferId())
                .orElseThrow(() -> new BankTransferNotFoundException(event.transferId()));

        if (!saga.getCorrelationId().equals(event.correlationId())) {
            log.warn(
                    "Ignoring fraud analysis event with stale correlation transferId={} correlationId={}",
                    event.transferId(),
                    event.correlationId()
            );
            return;
        }

        if (saga.getStatus() != SagaStatus.RUNNING) {
            log.info(
                    "Ignoring fraud analysis event for finalized saga transferId={} correlationId={} status={}",
                    event.transferId(),
                    event.correlationId(),
                    saga.getStatus()
            );
            return;
        }

        if (saga.getCurrentStep() != SagaStep.FRAUD_ANALYSIS) {
            log.info(
                    "Ignoring duplicate or outdated fraud analysis event transferId={} correlationId={} currentStep={}",
                    event.transferId(),
                    event.correlationId(),
                    saga.getCurrentStep()
            );
            return;
        }

        switch (event.status()) {
            case APPROVED -> handleApproved(saga, event);
            case REJECTED -> handleRejected(saga, event);
            default -> throw new InvalidBankTransferException(
                    "Fraud analysis status must be APPROVED or REJECTED"
            );
        }
    }

    private void handleApproved(TransferSaga saga, FraudAnalysisCompleted event) {
        saga.setCurrentStep(SagaStep.DEBIT_SOURCE);
        transferSagaRepository.saveAndFlush(saga);
        log.info(
                "Fraud analysis approved; advancing saga transferId={} correlationId={} sagaId={}",
                event.transferId(),
                event.correlationId(),
                saga.getId()
        );

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                log.info(
                        "Requesting source debit after fraud approval transferId={} correlationId={} sagaId={}",
                        event.transferId(),
                        event.correlationId(),
                        saga.getId()
                );
                sagaCommandProducer.requestDebit(saga.getTransfer());
            }
        });
    }

    private void handleRejected(TransferSaga saga, FraudAnalysisCompleted event) {
        String failureReason = buildFailureReason(event.reasons());
        saga.setStatus(SagaStatus.FAILED);
        saga.setCurrentStep(SagaStep.FINISHED);
        bankTransferService.failTransfer(event.transferId(), failureReason);
        transferSagaRepository.saveAndFlush(saga);
        log.info(
                "Fraud analysis rejected; saga finished transferId={} correlationId={} sagaId={}",
                event.transferId(),
                event.correlationId(),
                saga.getId()
        );
    }

    private void validateEvent(FraudAnalysisCompleted event) {
        if (event == null || event.transferId() == null) {
            throw new InvalidBankTransferException("transferId is required");
        }
        if (event.correlationId() == null) {
            throw new InvalidBankTransferException("correlationId is required");
        }
        if (event.status() == null) {
            throw new InvalidBankTransferException("Fraud analysis status is required");
        }
    }

    private String buildFailureReason(List<String> reasons) {
        String failureReason = reasons == null
                ? ""
                : reasons.stream()
                        .filter(reason -> reason != null && !reason.isBlank())
                        .reduce((first, second) -> first + ", " + second)
                        .orElse("");
        if (failureReason.isBlank()) {
            failureReason = "Fraud analysis rejected";
        }
        if (failureReason.length() > MAX_FAILURE_REASON_LENGTH) {
            throw new InvalidBankTransferException(
                    "Fraud analysis rejection reasons must not exceed "
                            + MAX_FAILURE_REASON_LENGTH + " characters"
            );
        }
        return failureReason;
    }
}
