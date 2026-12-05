package com.example.transaction.exception;

import com.example.transaction.enums.TransferStatus;

import java.util.UUID;

public class InvalidBankTransferStatusException extends RuntimeException {

    public InvalidBankTransferStatusException(UUID transferId, TransferStatus status) {
        super("Cannot update bank transfer transferId: " + transferId + " from status: " + status);
    }
}
