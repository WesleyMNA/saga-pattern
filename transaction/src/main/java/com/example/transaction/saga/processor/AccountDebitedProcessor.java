package com.example.transaction.saga.processor;

import com.example.transaction.entity.TransferSaga;
import com.example.transaction.messaging.event.AccountDebited;
import com.example.transaction.repository.TransferSagaRepository;
import com.example.transaction.saga.SagaCommandProducer;
import com.example.transaction.saga.SagaEventProcessor;
import com.example.transaction.saga.SagaStatus;
import com.example.transaction.saga.SagaStep;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
public class AccountDebitedProcessor extends SagaEventProcessorSupport
        implements SagaEventProcessor<AccountDebited> {

    private final TransferSagaRepository transferSagaRepository;
    private final SagaCommandProducer sagaCommandProducer;

    public AccountDebitedProcessor(
            TransferSagaRepository transferSagaRepository,
            SagaCommandProducer sagaCommandProducer
    ) {
        super(transferSagaRepository);
        this.transferSagaRepository = transferSagaRepository;
        this.sagaCommandProducer = sagaCommandProducer;
    }

    @Override
    public Class<AccountDebited> eventType() {
        return AccountDebited.class;
    }

    @Override
    @Transactional
    public void process(AccountDebited event) {
        if (event == null) {
            throw new IllegalArgumentException("AccountDebited event is required");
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
        saga.setCurrentStep(SagaStep.CREDIT_DESTINATION);
        transferSagaRepository.saveAndFlush(saga);
        log.info(
                "Source debit confirmed; advancing saga transferId={} correlationId={} operationId={} sagaId={}",
                event.transferId(),
                event.correlationId(),
                event.operationId(),
                saga.getId()
        );
        afterCommit(() -> sagaCommandProducer.requestCredit(saga.getTransfer()));
    }
}
