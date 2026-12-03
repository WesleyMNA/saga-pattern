package com.example.fraud.service;

import com.example.fraud.dto.FraudAnalysisOutcome;
import com.example.fraud.entity.FraudAnalysis;
import com.example.fraud.exception.FraudAnalysisNotFoundException;
import com.example.fraud.exception.FraudAnalysisProcessingConflictException;
import com.example.fraud.exception.InvalidTransferException;
import com.example.fraud.repository.FraudAnalysisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class FraudAnalysisService {

    private static final int MAX_ACCOUNT_NUMBER_LENGTH = 50;

    private final FraudAnalysisRepository fraudAnalysisRepository;
    private final FraudAnalysisTransactionService transactionService;

    public FraudAnalysis analyzeTransfer(
            UUID transferId,
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount
    ) {
        return analyzeTransferWithOutcome(transferId, sourceAccountNumber, destinationAccountNumber, amount)
                .analysis();
    }

    public FraudAnalysisOutcome analyzeTransferWithOutcome(
            UUID transferId,
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount
    ) {
        validateTransfer(transferId, sourceAccountNumber, destinationAccountNumber, amount);

        Optional<FraudAnalysis> existingAnalysis = fraudAnalysisRepository.findByTransferId(transferId);
        if (existingAnalysis.isPresent()) {
            return new FraudAnalysisOutcome(existingAnalysis.get(), false);
        }

        try {
            return transactionService.analyze(
                    transferId,
                    sourceAccountNumber,
                    destinationAccountNumber,
                    amount
            );
        } catch (FraudAnalysisProcessingConflictException exception) {
            return fraudAnalysisRepository.findByTransferId(transferId)
                    .map(analysis -> new FraudAnalysisOutcome(analysis, false))
                    .orElseThrow(() -> exception);
        }
    }

    @Transactional(readOnly = true)
    public FraudAnalysis getAnalysis(UUID transferId) {
        if (transferId == null) {
            throw new InvalidTransferException("transferId is required");
        }
        return fraudAnalysisRepository.findByTransferId(transferId)
                .orElseThrow(() -> new FraudAnalysisNotFoundException(transferId));
    }

    private void validateTransfer(
            UUID transferId,
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount
    ) {
        if (transferId == null) {
            throw new InvalidTransferException("transferId is required");
        }
        if (sourceAccountNumber == null || sourceAccountNumber.isBlank()
                || sourceAccountNumber.length() > MAX_ACCOUNT_NUMBER_LENGTH) {
            throw new InvalidTransferException("sourceAccountNumber must contain 1 to 50 characters");
        }
        if (destinationAccountNumber == null || destinationAccountNumber.isBlank()
                || destinationAccountNumber.length() > MAX_ACCOUNT_NUMBER_LENGTH) {
            throw new InvalidTransferException("destinationAccountNumber must contain 1 to 50 characters");
        }
        if (sourceAccountNumber.equals(destinationAccountNumber)) {
            throw new InvalidTransferException("source and destination accounts must be different");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidTransferException("amount must be greater than zero");
        }
    }
}
