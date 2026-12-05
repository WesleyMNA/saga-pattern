package com.example.transaction.repository;

import com.example.transaction.entity.BankTransfer;
import com.example.transaction.enums.TransferStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BankTransferRepository extends JpaRepository<BankTransfer, UUID> {

    @Override
    Optional<BankTransfer> findById(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select transfer from BankTransfer transfer where transfer.id = :id")
    Optional<BankTransfer> findByIdForUpdate(@Param("id") UUID id);

    List<BankTransfer> findBySourceAccountNumber(String sourceAccountNumber);

    List<BankTransfer> findByDestinationAccountNumber(String destinationAccountNumber);

    List<BankTransfer> findByStatus(TransferStatus status);
}
