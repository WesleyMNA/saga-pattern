package com.example.transaction.exception;

import java.util.UUID;

public class BankTransferNotFoundException extends RuntimeException {

    public BankTransferNotFoundException(UUID transferId) {
        super("Bank transfer not found for transferId: " + transferId);
    }
}
