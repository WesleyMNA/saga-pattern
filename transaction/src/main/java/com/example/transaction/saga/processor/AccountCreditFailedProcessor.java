package com.example.transaction.saga.processor;

import com.example.transaction.entity.TransferSaga;
import com.example.transaction.messaging.event.AccountCreditFailed;
import com.example.transaction.repository.TransferSagaRepository;
import com.example.transaction.saga.SagaCommandProducer;
import com.example.transaction.saga.SagaEventProcessor;
import com.example.transaction.saga.SagaStatus;
import com.example.transaction.saga.SagaStep;
import com.example.transaction.service.BankTransferService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
public class AccountCreditFailedProcessor extends SagaEventProcessorSupport
        implements SagaEventProcessor<AccountCreditFailed> {

    private final TransferSagaRepository transferSagaRepository;
    private final BankTransferService bankTransferService;
    private final SagaCommandProducer sagaCommandProducer;

    public AccountCreditFailedProcessor(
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
    public Class<AccountCreditFailed> eventType() {
        return AccountCreditFailed.class;
    }

    @Override
    @Transactional
    public void process(AccountCreditFailed event) {
        if (event == null) {
            throw new IllegalArgumentException("AccountCreditFailed event is required");
        }

        var currentSaga = findCurrentSaga(
                event.transferId(),
                event.correlationId(),
                event.operationId(),
                SagaStatus.RUNNING,
                SagaStep.CREDIT_DESTINATION,
                TransferSaga::getCreditOperationId
        );
        if (currentSaga.isEmpty()) {
            return;
        }

        TransferSaga saga = currentSaga.get();
        String failureReason = requiredFailureReason(event.reason(), "Destination account credit failed");
        bankTransferService.recordFailureReason(event.transferId(), failureReason);
        saga.setStatus(SagaStatus.COMPENSATING);
        saga.setCurrentStep(SagaStep.COMPENSATE_DEBIT);
        transferSagaRepository.saveAndFlush(saga);
        log.info(
                "Destination credit failed; requesting debit reversal transferId={} correlationId={} "
                        + "operationId={} sagaId={}",
                event.transferId(),
                event.correlationId(),
                event.operationId(),
                saga.getId()
        );
        afterCommit(() -> sagaCommandProducer.requestDebitReversal(saga.getTransfer()));
    }
}
