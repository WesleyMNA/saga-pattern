package com.example.transaction.saga;

import com.example.transaction.entity.BankTransfer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SagaStartAfterCommit {

    private final SagaCommandProducer sagaCommandProducer;

    public void register(BankTransfer transfer, UUID sagaId) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                log.info(
                        "Starting transfer saga after commit transferId={} sagaId={}",
                        transfer.getId(),
                        sagaId
                );
                try {
                    sagaCommandProducer.requestFraudAnalysis(transfer);
                } catch (RuntimeException exception) {
                    log.error(
                            "Failed to start transfer saga after commit transferId={} sagaId={}",
                            transfer.getId(),
                            sagaId,
                            exception
                    );
                    throw exception;
                }
            }
        });
    }
}
