package com.example.transaction.exception;

public class InvalidBankTransferException extends RuntimeException {

    public InvalidBankTransferException(String message) {
        super(message);
    }
}
