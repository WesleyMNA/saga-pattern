package com.example.transaction.saga.processor;

import com.example.transaction.entity.TransferSaga;
import com.example.transaction.exception.InvalidBankTransferException;
import com.example.transaction.messaging.event.FraudAnalysisCompleted;
import com.example.transaction.repository.TransferSagaRepository;
import com.example.transaction.saga.SagaCommandProducer;
import com.example.transaction.saga.SagaEventProcessor;
import com.example.transaction.saga.SagaStatus;
import com.example.transaction.saga.SagaStep;
import com.example.transaction.service.BankTransferService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@Slf4j
public class FraudAnalysisCompletedProcessor extends SagaEventProcessorSupport
        implements SagaEventProcessor<FraudAnalysisCompleted> {

    private final TransferSagaRepository transferSagaRepository;
    private final BankTransferService bankTransferService;
    private final SagaCommandProducer sagaCommandProducer;

    public FraudAnalysisCompletedProcessor(
            TransferSagaRepository transferSagaRepository,
            BankTransferService bankTransferService,
            SagaCommandProducer sagaCommandProducer
    ) {
        super(transferSagaRepository);
        this.transferSagaRepository = transferSagaRepository;
        this.bankTransferService = bankTransferService;
        this.sagaCommandProducer = sagaCommandProducer;
    }

    @Override
    public Class<FraudAnalysisCompleted> eventType() {
        return FraudAnalysisCompleted.class;
    }

    @Override
    @Transactional
    public void process(FraudAnalysisCompleted event) {
        validateStatus(event);
        var currentSaga = findCurrentSaga(
                event.transferId(),
                event.correlationId(),
                SagaStatus.RUNNING,
                SagaStep.FRAUD_ANALYSIS
        );
        if (currentSaga.isEmpty()) {
            return;
        }
        TransferSaga saga = currentSaga.get();

        switch (event.status()) {
            case "APPROVED" -> handleApproved(saga, event);
            case "REJECTED" -> handleRejected(saga, event);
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

        afterCommit(() -> {
            log.info(
                    "Requesting source debit after fraud approval transferId={} correlationId={} sagaId={}",
                    event.transferId(),
                    event.correlationId(),
                    saga.getId()
            );
            sagaCommandProducer.requestDebit(saga.getTransfer());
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

    private void validateStatus(FraudAnalysisCompleted event) {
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
                : reasons.stream().filter(Objects::nonNull).map(String::trim)
                        .filter(reason -> !reason.isBlank())
                        .collect(Collectors.joining(", "));
        return requiredFailureReason(failureReason, "Fraud analysis rejected");
    }
}
