package com.example.transaction.service;

import com.example.transaction.entity.BankTransfer;
import com.example.transaction.entity.TransferSaga;
import com.example.transaction.enums.TransferStatus;
import com.example.transaction.exception.BankTransferNotFoundException;
import com.example.transaction.exception.InvalidBankTransferException;
import com.example.transaction.exception.InvalidBankTransferStatusException;
import com.example.transaction.messaging.producer.NotificationProducer;
import com.example.transaction.repository.BankTransferRepository;
import com.example.transaction.repository.TransferSagaRepository;
import com.example.transaction.saga.SagaStartAfterCommit;
import com.example.transaction.saga.SagaStatus;
import com.example.transaction.saga.SagaStep;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@RequiredArgsConstructor
@Service
@Slf4j
public class BankTransferService {

    private static final int MAX_ACCOUNT_NUMBER_LENGTH = 50;
    private static final int MAX_FAILURE_REASON_LENGTH = 500;

    private final BankTransferRepository bankTransferRepository;
    private final TransferSagaRepository transferSagaRepository;
    private final SagaStartAfterCommit sagaStartAfterCommit;
    private final NotificationProducer notificationProducer;

    @Transactional
    public BankTransfer createTransfer(
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount
    ) {
        validateTransfer(sourceAccountNumber, destinationAccountNumber, amount);

        BankTransfer transfer = new BankTransfer(
                sourceAccountNumber,
                destinationAccountNumber,
                amount,
                TransferStatus.PROCESSING
        );
        BankTransfer savedTransfer = bankTransferRepository.saveAndFlush(transfer);

        TransferSaga saga = new TransferSaga(savedTransfer, SagaStep.FRAUD_ANALYSIS, SagaStatus.RUNNING);
        TransferSaga savedSaga = transferSagaRepository.saveAndFlush(saga);

        log.info(
                "Created bank transfer and saga transferId={} sagaId={} transferStatus={} sagaStatus={}",
                savedTransfer.getId(),
                savedSaga.getId(),
                savedTransfer.getStatus(),
                savedSaga.getStatus()
        );

        sagaStartAfterCommit.register(savedTransfer, savedSaga.getId());

        return savedTransfer;
    }

    @Transactional(readOnly = true)
    public BankTransfer getTransfer(UUID transferId) {
        if (transferId == null) {
            throw new InvalidBankTransferException("transferId is required");
        }

        log.info("Retrieving bank transfer transferId={}", transferId);
        return bankTransferRepository.findById(transferId)
                .orElseThrow(() -> new BankTransferNotFoundException(transferId));
    }

    @Transactional
    public BankTransfer completeTransfer(UUID transferId) {
        BankTransfer transfer = findTransferForUpdate(transferId);
        ensureProcessing(transfer);

        transfer.setStatus(TransferStatus.COMPLETED);
        transfer.setFailureReason(null);
        BankTransfer updatedTransfer = bankTransferRepository.save(transfer);
        notificationProducer.publishTransferCompleted(updatedTransfer, findCorrelationId(transferId));
        log.info("Completed bank transfer transferId={}", transferId);
        return updatedTransfer;
    }

    @Transactional
    public BankTransfer failTransfer(UUID transferId, String failureReason) {
        validateFailureReasonLength(failureReason);

        BankTransfer transfer = findTransferForUpdate(transferId);
        ensureProcessing(transfer);

        transfer.setStatus(TransferStatus.FAILED);
        transfer.setFailureReason(failureReason);
        BankTransfer updatedTransfer = bankTransferRepository.save(transfer);
        notificationProducer.publishTransferFailed(updatedTransfer, findCorrelationId(transferId));
        log.info("Failed bank transfer transferId={} reason={}", transferId, failureReason);
        return updatedTransfer;
    }

    @Transactional
    public BankTransfer recordFailureReason(UUID transferId, String failureReason) {
        validateFailureReasonLength(failureReason);
        BankTransfer transfer = findTransferForUpdate(transferId);
        ensureProcessing(transfer);

        transfer.setFailureReason(failureReason);
        return bankTransferRepository.save(transfer);
    }

    private BankTransfer findTransferForUpdate(UUID transferId) {
        if (transferId == null) {
            throw new InvalidBankTransferException("transferId is required");
        }

        log.info("Updating bank transfer transferId={}", transferId);
        return bankTransferRepository.findByIdForUpdate(transferId)
                .orElseThrow(() -> new BankTransferNotFoundException(transferId));
    }

    private UUID findCorrelationId(UUID transferId) {
        return transferSagaRepository.findByTransfer_Id(transferId)
                .orElseThrow(() -> new BankTransferNotFoundException(transferId))
                .getCorrelationId();
    }

    private void ensureProcessing(BankTransfer transfer) {
        if (transfer.getStatus() != TransferStatus.PROCESSING) {
            throw new InvalidBankTransferStatusException(transfer.getId(), transfer.getStatus());
        }
    }

    private void validateFailureReasonLength(String failureReason) {
        if (failureReason != null && failureReason.length() > MAX_FAILURE_REASON_LENGTH) {
            throw new InvalidBankTransferException(
                    "failureReason must not exceed " + MAX_FAILURE_REASON_LENGTH + " characters"
            );
        }
    }

    private void validateTransfer(String sourceAccountNumber, String destinationAccountNumber, BigDecimal amount) {
        if (sourceAccountNumber == null || sourceAccountNumber.isBlank()
                || sourceAccountNumber.length() > MAX_ACCOUNT_NUMBER_LENGTH) {
            throw new InvalidBankTransferException("sourceAccountNumber must contain 1 to 50 characters");
        }
        if (destinationAccountNumber == null || destinationAccountNumber.isBlank()
                || destinationAccountNumber.length() > MAX_ACCOUNT_NUMBER_LENGTH) {
            throw new InvalidBankTransferException("destinationAccountNumber must contain 1 to 50 characters");
        }
        if (sourceAccountNumber.equals(destinationAccountNumber)) {
            throw new InvalidBankTransferException("source and destination accounts must be different");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidBankTransferException("amount must be greater than zero");
        }
    }
}
