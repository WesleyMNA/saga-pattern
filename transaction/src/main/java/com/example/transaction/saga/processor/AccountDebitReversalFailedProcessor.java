package com.example.transaction.saga.processor;

import com.example.transaction.entity.TransferSaga;
import com.example.transaction.messaging.event.AccountDebitReversalFailed;
import com.example.transaction.repository.TransferSagaRepository;
import com.example.transaction.saga.SagaEventProcessor;
import com.example.transaction.saga.SagaStatus;
import com.example.transaction.saga.SagaStep;
import com.example.transaction.service.BankTransferService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
public class AccountDebitReversalFailedProcessor extends SagaEventProcessorSupport
        implements SagaEventProcessor<AccountDebitReversalFailed> {

    private final TransferSagaRepository transferSagaRepository;
    private final BankTransferService bankTransferService;

    public AccountDebitReversalFailedProcessor(
            TransferSagaRepository transferSagaRepository,
            BankTransferService bankTransferService
    ) {
        super(transferSagaRepository);
        this.transferSagaRepository = transferSagaRepository;
        this.bankTransferService = bankTransferService;
    }

    @Override
    public Class<AccountDebitReversalFailed> eventType() {
        return AccountDebitReversalFailed.class;
    }

    @Override
    @Transactional
    public void process(AccountDebitReversalFailed event) {
        if (event == null) {
            throw new IllegalArgumentException("AccountDebitReversalFailed event is required");
        }

        var currentSaga = findCurrentSaga(
                event.transferId(),
                event.correlationId(),
                event.operationId(),
                SagaStatus.COMPENSATING,
                SagaStep.COMPENSATE_DEBIT,
                TransferSaga::getDebitReversalOperationId
        );
        if (currentSaga.isEmpty()) {
            return;
        }

        TransferSaga saga = currentSaga.get();
        String compensationFailure = requiredFailureReason(event.reason(), "Source debit reversal failed");
        String existingFailure = bankTransferService.getTransfer(event.transferId()).getFailureReason();
        String failureReason = appendFailureReason(existingFailure, compensationFailure);
        saga.setStatus(SagaStatus.COMPENSATION_FAILED);
        saga.setCurrentStep(SagaStep.COMPENSATE_DEBIT);
        bankTransferService.recordFailureReason(event.transferId(), failureReason);
        transferSagaRepository.saveAndFlush(saga);
        log.error(
                "Debit reversal failed; saga requires recovery transferId={} correlationId={} "
                        + "operationId={} sagaId={}",
                event.transferId(),
                event.correlationId(),
                event.operationId(),
                saga.getId()
        );
    }
}
