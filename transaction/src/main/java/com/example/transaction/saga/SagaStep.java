package com.example.transaction.saga;

public enum SagaStep {
    FRAUD_ANALYSIS,
    DEBIT_SOURCE,
    CREDIT_DESTINATION,
    COMPENSATE_DEBIT,
    FINISHED
}
