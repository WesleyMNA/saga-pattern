package com.example.transaction.saga.processor;

import com.example.transaction.messaging.event.AccountDebitReversed;
import com.example.transaction.saga.SagaEventProcessor;
import org.springframework.stereotype.Component;

@Component
public class AccountDebitReversedProcessor implements SagaEventProcessor<AccountDebitReversed> {

    @Override
    public Class<AccountDebitReversed> eventType() {
        return AccountDebitReversed.class;
    }

    @Override
    public void process(AccountDebitReversed event) {
        throw new UnsupportedOperationException("Saga orchestration is not implemented");
    }
}
