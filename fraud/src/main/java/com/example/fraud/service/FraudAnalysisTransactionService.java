package com.example.fraud.service;

import com.example.fraud.dto.FraudAnalysisOutcome;
import com.example.fraud.entity.FraudAnalysis;
import com.example.fraud.enums.FraudStatus;
import com.example.fraud.exception.FraudAnalysisProcessingConflictException;
import com.example.fraud.repository.FraudAnalysisRepository;
import com.example.fraud.service.rule.FraudRule;
import com.example.fraud.service.rule.FraudRuleContext;
import com.example.fraud.enums.FraudRuleViolation;
import jakarta.persistence.PersistenceException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class FraudAnalysisTransactionService {

    private final FraudAnalysisRepository fraudAnalysisRepository;
    private final List<FraudRule> fraudRules;

    @Transactional
    public FraudAnalysisOutcome analyze(
            UUID transferId,
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount
    ) {
        Optional<FraudAnalysis> existingAnalysis = fraudAnalysisRepository.findByTransferId(transferId);
        if (existingAnalysis.isPresent()) {
            return new FraudAnalysisOutcome(existingAnalysis.get(), false);
        }

        var windowStart = LocalDateTime.now().minusMinutes(1);
        long recentTransferCount = fraudAnalysisRepository
                .countDistinctTransfersBySourceAccountNumberSince(sourceAccountNumber, windowStart);
        var context = new FraudRuleContext(
                sourceAccountNumber,
                destinationAccountNumber,
                amount,
                recentTransferCount
        );
        String reasons = fraudRules.stream()
                .map(rule -> rule.evaluate(context))
                .flatMap(Optional::stream)
                .map(FraudRuleViolation::name)
                .collect(Collectors.joining(","));
        var status = reasons.isEmpty() ? FraudStatus.APPROVED : FraudStatus.REJECTED;
        var analysis = new FraudAnalysis(
                transferId,
                sourceAccountNumber,
                destinationAccountNumber,
                amount,
                status,
                reasons.isEmpty() ? null : reasons
        );

        try {
            return new FraudAnalysisOutcome(fraudAnalysisRepository.saveAndFlush(analysis), true);
        } catch (DataIntegrityViolationException | PersistenceException exception) {
            throw new FraudAnalysisProcessingConflictException(transferId, exception);
        }
    }
}
