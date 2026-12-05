package com.example.transaction.saga.processor;

import com.example.transaction.messaging.event.AccountDebited;
import com.example.transaction.saga.SagaEventProcessor;
import org.springframework.stereotype.Component;

@Component
public class AccountDebitedProcessor implements SagaEventProcessor<AccountDebited> {

    @Override
    public Class<AccountDebited> eventType() {
        return AccountDebited.class;
    }

    @Override
    public void process(AccountDebited event) {
        throw new UnsupportedOperationException("Saga orchestration is not implemented");
    }
}
