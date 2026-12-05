package com.example.transaction.repository;

import com.example.transaction.domain.TransferSaga;
import com.example.transaction.saga.SagaStatus;
import com.example.transaction.saga.SagaStep;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransferSagaRepository extends JpaRepository<TransferSaga, UUID> {

    Optional<TransferSaga> findByTransfer_Id(UUID transferId);

    List<TransferSaga> findByStatus(SagaStatus status);

    List<TransferSaga> findByCurrentStep(SagaStep currentStep);
}
