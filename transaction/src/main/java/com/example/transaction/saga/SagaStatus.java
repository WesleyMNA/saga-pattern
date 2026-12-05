package com.example.transaction.saga;

public enum SagaStatus {
    RUNNING,
    COMPLETED,
    FAILED,
    COMPENSATING,
    COMPENSATION_FAILED
}
