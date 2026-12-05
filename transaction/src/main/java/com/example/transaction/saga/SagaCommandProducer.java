package com.example.transaction.saga;

import com.example.transaction.entity.TransferSaga;
import com.example.transaction.entity.BankTransfer;
import com.example.transaction.messaging.event.CreditAccountRequested;
import com.example.transaction.messaging.event.DebitAccountRequested;
import com.example.transaction.messaging.event.FraudAnalysisRequested;
import com.example.transaction.messaging.event.ReverseDebitRequested;
import com.example.transaction.messaging.producer.AccountOperationProducer;
import com.example.transaction.messaging.producer.FraudAnalysisProducer;
import com.example.transaction.repository.TransferSagaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SagaCommandProducer {

    private final TransferSagaRepository transferSagaRepository;
    private final FraudAnalysisProducer fraudAnalysisProducer;
    private final AccountOperationProducer accountOperationProducer;

    public void requestFraudAnalysis(BankTransfer transfer) {
        TransferSaga saga = findSaga(transfer);
        log.info(
                "Requesting fraud analysis transferId={} correlationId={}",
                transfer.getId(),
                saga.getCorrelationId()
        );
        fraudAnalysisProducer.requestFraudAnalysis(new FraudAnalysisRequested(
                transfer.getId(),
                saga.getCorrelationId(),
                transfer.getSourceAccountNumber(),
                transfer.getDestinationAccountNumber(),
                transfer.getAmount()
        ));
    }

    public void requestDebit(BankTransfer transfer) {
        TransferSaga saga = findSaga(transfer);
        log.info(
                "Requesting debit transferId={} correlationId={} operationId={}",
                transfer.getId(),
                saga.getCorrelationId(),
                saga.getDebitOperationId()
        );
        accountOperationProducer.requestDebit(new DebitAccountRequested(
                transfer.getId(),
                saga.getCorrelationId(),
                saga.getDebitOperationId(),
                transfer.getSourceAccountNumber(),
                transfer.getAmount()
        ));
    }

    public void requestCredit(BankTransfer transfer) {
        TransferSaga saga = findSaga(transfer);
        log.info(
                "Requesting credit transferId={} correlationId={} operationId={}",
                transfer.getId(),
                saga.getCorrelationId(),
                saga.getCreditOperationId()
        );
        accountOperationProducer.requestCredit(new CreditAccountRequested(
                transfer.getId(),
                saga.getCorrelationId(),
                saga.getCreditOperationId(),
                transfer.getDestinationAccountNumber(),
                transfer.getAmount()
        ));
    }

    public void requestDebitReversal(BankTransfer transfer) {
        TransferSaga saga = findSaga(transfer);
        log.info(
                "Requesting debit reversal transferId={} correlationId={} operationId={}",
                transfer.getId(),
                saga.getCorrelationId(),
                saga.getDebitReversalOperationId()
        );
        accountOperationProducer.requestDebitReversal(new ReverseDebitRequested(
                transfer.getId(),
                saga.getCorrelationId(),
                saga.getDebitReversalOperationId(),
                transfer.getSourceAccountNumber(),
                transfer.getAmount()
        ));
    }

    private TransferSaga findSaga(BankTransfer transfer) {
        if (transfer == null || transfer.getId() == null) {
            throw new IllegalArgumentException("A persisted bank transfer is required");
        }

        return transferSagaRepository.findByTransfer_Id(transfer.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Transfer saga not found for transferId: " + transfer.getId()
                ));
    }
}
