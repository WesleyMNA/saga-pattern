package com.example.transaction.repository;

import com.example.transaction.entity.TransferSaga;
import jakarta.persistence.LockModeType;
import com.example.transaction.saga.SagaStatus;
import com.example.transaction.saga.SagaStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransferSagaRepository extends JpaRepository<TransferSaga, UUID> {

    Optional<TransferSaga> findByTransfer_Id(UUID transferId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select saga from TransferSaga saga where saga.transfer.id = :transferId")
    Optional<TransferSaga> findByTransferIdForUpdate(@Param("transferId") UUID transferId);

    List<TransferSaga> findByStatus(SagaStatus status);

    List<TransferSaga> findByCurrentStep(SagaStep currentStep);
}
