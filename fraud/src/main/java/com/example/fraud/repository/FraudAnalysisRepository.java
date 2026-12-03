package com.example.fraud.repository;

import com.example.fraud.entity.FraudAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface FraudAnalysisRepository extends JpaRepository<FraudAnalysis, UUID> {

    Optional<FraudAnalysis> findByTransferId(UUID transferId);

    @Query("""
            select count(distinct analysis.transferId)
            from FraudAnalysis analysis
            where analysis.sourceAccountNumber = :sourceAccountNumber
              and analysis.createdAt >= :windowStart
            """)
    long countDistinctTransfersBySourceAccountNumberSince(
            @Param("sourceAccountNumber") String sourceAccountNumber,
            @Param("windowStart") LocalDateTime windowStart
    );
}
