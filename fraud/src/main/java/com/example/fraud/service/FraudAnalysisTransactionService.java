package com.example.fraud.service;

import com.example.fraud.entity.FraudAnalysis;
import com.example.fraud.enums.FraudStatus;
import com.example.fraud.exception.FraudAnalysisProcessingConflictException;
import com.example.fraud.repository.FraudAnalysisRepository;
import com.example.fraud.service.rule.FraudRule;
import com.example.fraud.service.rule.FraudRuleContext;
import com.example.fraud.enums.FraudRuleViolation;
import jakarta.persistence.PersistenceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
@Slf4j
public class FraudAnalysisTransactionService {

    private final FraudAnalysisRepository fraudAnalysisRepository;
    private final List<FraudRule> fraudRules;

    @Transactional
    public FraudAnalysis analyze(
            UUID transferId,
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount
    ) {
        Optional<FraudAnalysis> existingAnalysis = fraudAnalysisRepository.findByTransferId(transferId);
        if (existingAnalysis.isPresent()) {
            log.info(
                    "Returning existing fraud analysis for duplicate transferId={} status={}",
                    transferId,
                    existingAnalysis.get().getStatus()
            );
            return existingAnalysis.get();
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
        var violations = new ArrayList<FraudRuleViolation>();
        for (FraudRule rule : fraudRules) {
            log.debug("Evaluating fraud rule={} transferId={}", rule.getClass().getSimpleName(), transferId);
            rule.evaluate(context).ifPresent(violation -> {
                violations.add(violation);
                log.info("Fraud rule matched transferId={} reason={}", transferId, violation);
            });
        }
        String reasons = violations.stream()
                .map(FraudRuleViolation::name)
                .collect(Collectors.joining(","));
        var status = reasons.isEmpty() ? FraudStatus.APPROVED : FraudStatus.REJECTED;
        log.info("Fraud analysis decision transferId={} status={} reason={}", transferId, status, reasons);
        var analysis = new FraudAnalysis(
                transferId,
                sourceAccountNumber,
                destinationAccountNumber,
                amount,
                status,
                reasons.isEmpty() ? null : reasons
        );

        try {
            FraudAnalysis persistedAnalysis = fraudAnalysisRepository.saveAndFlush(analysis);
            log.info(
                    "Persisted fraud analysis transferId={} status={}",
                    transferId,
                    persistedAnalysis.getStatus()
            );
            return persistedAnalysis;
        } catch (DataIntegrityViolationException | PersistenceException exception) {
            log.error("Failed to persist fraud analysis transferId={}", transferId, exception);
            throw new FraudAnalysisProcessingConflictException(transferId, exception);
        }
    }
}
