package com.example.fraud.exception;

import java.util.UUID;

public class FraudAnalysisProcessingConflictException extends RuntimeException {

    public FraudAnalysisProcessingConflictException(UUID transferId, Throwable cause) {
        super("Could not persist fraud analysis for transferId: " + transferId, cause);
    }
}
