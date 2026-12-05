package com.example.transaction.saga.processor;

import com.example.transaction.entity.TransferSaga;
import com.example.transaction.messaging.event.AccountDebitReversed;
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
public class AccountDebitReversedProcessor extends SagaEventProcessorSupport
        implements SagaEventProcessor<AccountDebitReversed> {

    private static final String CREDIT_FAILURE_FALLBACK = "Destination account credit failed";

    private final TransferSagaRepository transferSagaRepository;
    private final BankTransferService bankTransferService;

    public AccountDebitReversedProcessor(
            TransferSagaRepository transferSagaRepository,
            BankTransferService bankTransferService
    ) {
        super(transferSagaRepository);
        this.transferSagaRepository = transferSagaRepository;
        this.bankTransferService = bankTransferService;
    }

    @Override
    public Class<AccountDebitReversed> eventType() {
        return AccountDebitReversed.class;
    }

    @Override
    @Transactional
    public void process(AccountDebitReversed event) {
        if (event == null) {
            throw new IllegalArgumentException("AccountDebitReversed event is required");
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
        String creditFailureReason = bankTransferService.getTransfer(event.transferId()).getFailureReason();
        String failureReason = appendFailureReason(
                requiredFailureReason(creditFailureReason, CREDIT_FAILURE_FALLBACK),
                "Source debit reversal completed successfully"
        );
        saga.setStatus(SagaStatus.FAILED);
        saga.setCurrentStep(SagaStep.FINISHED);
        bankTransferService.failTransfer(event.transferId(), failureReason);
        transferSagaRepository.saveAndFlush(saga);
        log.info(
                "Debit reversal confirmed; saga failed with compensation completed transferId={} "
                        + "correlationId={} operationId={} sagaId={}",
                event.transferId(),
                event.correlationId(),
                event.operationId(),
                saga.getId()
        );
    }
}
