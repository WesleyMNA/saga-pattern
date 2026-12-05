package com.example.transaction.saga.processor;

import com.example.transaction.entity.TransferSaga;
import com.example.transaction.messaging.event.AccountDebitFailed;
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
public class AccountDebitFailedProcessor extends SagaEventProcessorSupport
        implements SagaEventProcessor<AccountDebitFailed> {

    private final TransferSagaRepository transferSagaRepository;
    private final BankTransferService bankTransferService;

    public AccountDebitFailedProcessor(
            TransferSagaRepository transferSagaRepository,
            BankTransferService bankTransferService
    ) {
        super(transferSagaRepository);
        this.transferSagaRepository = transferSagaRepository;
        this.bankTransferService = bankTransferService;
    }

    @Override
    public Class<AccountDebitFailed> eventType() {
        return AccountDebitFailed.class;
    }

    @Override
    @Transactional
    public void process(AccountDebitFailed event) {
        if (event == null) {
            throw new IllegalArgumentException("AccountDebitFailed event is required");
        }

        var currentSaga = findCurrentSaga(
                event.transferId(),
                event.correlationId(),
                event.operationId(),
                SagaStatus.RUNNING,
                SagaStep.DEBIT_SOURCE,
                TransferSaga::getDebitOperationId
        );
        if (currentSaga.isEmpty()) {
            return;
        }

        TransferSaga saga = currentSaga.get();
        String failureReason = requiredFailureReason(event.reason(), "Source account debit failed");
        saga.setStatus(SagaStatus.FAILED);
        saga.setCurrentStep(SagaStep.FINISHED);
        bankTransferService.failTransfer(event.transferId(), failureReason);
        transferSagaRepository.saveAndFlush(saga);
        log.info(
                "Source debit failed; saga finished transferId={} correlationId={} operationId={} sagaId={}",
                event.transferId(),
                event.correlationId(),
                event.operationId(),
                saga.getId()
        );
    }
}
