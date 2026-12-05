package com.example.transaction.saga;

import com.example.transaction.messaging.event.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SagaOrchestrator {

    public void handleFraudAnalysisCompleted(FraudAnalysisCompleted event) {
        throw new UnsupportedOperationException("Saga orchestration is not implemented");
    }

    public void handleAccountDebited(AccountDebited event) {
        throw new UnsupportedOperationException("Saga orchestration is not implemented");
    }

    public void handleAccountDebitFailed(AccountDebitFailed event) {
        throw new UnsupportedOperationException("Saga orchestration is not implemented");
    }

    public void handleAccountCredited(AccountCredited event) {
        throw new UnsupportedOperationException("Saga orchestration is not implemented");
    }

    public void handleAccountCreditFailed(AccountCreditFailed event) {
        throw new UnsupportedOperationException("Saga orchestration is not implemented");
    }

    public void handleAccountDebitReversed(AccountDebitReversed event) {
        throw new UnsupportedOperationException("Saga orchestration is not implemented");
    }

    public void handleAccountDebitReversalFailed(AccountDebitReversalFailed event) {
        throw new UnsupportedOperationException("Saga orchestration is not implemented");
    }
}
