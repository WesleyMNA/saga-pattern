package com.example.fraud.exception;

import java.util.UUID;

public class FraudAnalysisNotFoundException extends RuntimeException {

    public FraudAnalysisNotFoundException(UUID transferId) {
        super("Fraud analysis not found for transferId: " + transferId);
    }
}
