package com.example.transaction.saga.processor;

import com.example.transaction.messaging.event.AccountDebitReversalFailed;
import com.example.transaction.saga.SagaEventProcessor;
import org.springframework.stereotype.Component;

@Component
public class AccountDebitReversalFailedProcessor implements SagaEventProcessor<AccountDebitReversalFailed> {

    @Override
    public Class<AccountDebitReversalFailed> eventType() {
        return AccountDebitReversalFailed.class;
    }

    @Override
    public void process(AccountDebitReversalFailed event) {
        throw new UnsupportedOperationException("Saga orchestration is not implemented");
    }
}
