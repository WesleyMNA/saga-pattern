package com.example.transaction.saga;

import com.example.transaction.messaging.event.AccountCreditFailed;
import com.example.transaction.messaging.event.AccountCredited;
import com.example.transaction.messaging.event.AccountDebitFailed;
import com.example.transaction.messaging.event.AccountDebitReversalFailed;
import com.example.transaction.messaging.event.AccountDebitReversed;
import com.example.transaction.messaging.event.AccountDebited;
import com.example.transaction.messaging.event.FraudAnalysisCompleted;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SagaOrchestrator {

    private final SagaEventProcessorFactory processorFactory;

    public void handleFraudAnalysisCompleted(FraudAnalysisCompleted event) {
        processorFactory.getProcessor(FraudAnalysisCompleted.class).process(event);
    }

    public void handleAccountDebited(AccountDebited event) {
        processorFactory.getProcessor(AccountDebited.class).process(event);
    }

    public void handleAccountDebitFailed(AccountDebitFailed event) {
        processorFactory.getProcessor(AccountDebitFailed.class).process(event);
    }

    public void handleAccountCredited(AccountCredited event) {
        processorFactory.getProcessor(AccountCredited.class).process(event);
    }

    public void handleAccountCreditFailed(AccountCreditFailed event) {
        processorFactory.getProcessor(AccountCreditFailed.class).process(event);
    }

    public void handleAccountDebitReversed(AccountDebitReversed event) {
        processorFactory.getProcessor(AccountDebitReversed.class).process(event);
    }

    public void handleAccountDebitReversalFailed(AccountDebitReversalFailed event) {
        processorFactory.getProcessor(AccountDebitReversalFailed.class).process(event);
    }
}
