package com.example.transaction.repository;

import com.example.transaction.entity.BankTransfer;
import com.example.transaction.enums.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BankTransferRepository extends JpaRepository<BankTransfer, UUID> {

    @Override
    Optional<BankTransfer> findById(UUID id);

    List<BankTransfer> findBySourceAccountNumber(String sourceAccountNumber);

    List<BankTransfer> findByDestinationAccountNumber(String destinationAccountNumber);

    List<BankTransfer> findByStatus(TransferStatus status);
}
