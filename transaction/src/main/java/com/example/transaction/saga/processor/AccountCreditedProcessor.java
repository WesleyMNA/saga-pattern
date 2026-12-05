package com.example.transaction.saga.processor;

import com.example.transaction.entity.TransferSaga;
import com.example.transaction.messaging.event.AccountCredited;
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
public class AccountCreditedProcessor extends SagaEventProcessorSupport
        implements SagaEventProcessor<AccountCredited> {

    private final TransferSagaRepository transferSagaRepository;
    private final BankTransferService bankTransferService;

    public AccountCreditedProcessor(
            TransferSagaRepository transferSagaRepository,
            BankTransferService bankTransferService
    ) {
        super(transferSagaRepository);
        this.transferSagaRepository = transferSagaRepository;
        this.bankTransferService = bankTransferService;
    }

    @Override
    public Class<AccountCredited> eventType() {
        return AccountCredited.class;
    }

    @Override
    @Transactional
    public void process(AccountCredited event) {
        if (event == null) {
            throw new IllegalArgumentException("AccountCredited event is required");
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
        saga.setStatus(SagaStatus.COMPLETED);
        saga.setCurrentStep(SagaStep.FINISHED);
        bankTransferService.completeTransfer(event.transferId());
        transferSagaRepository.saveAndFlush(saga);
        log.info(
                "Destination credit confirmed; saga completed transferId={} correlationId={} operationId={} sagaId={}",
                event.transferId(),
                event.correlationId(),
                event.operationId(),
                saga.getId()
        );
    }
}
