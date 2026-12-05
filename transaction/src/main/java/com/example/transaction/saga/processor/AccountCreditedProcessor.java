package com.example.transaction.saga.processor;

import com.example.transaction.messaging.event.AccountCredited;
import com.example.transaction.saga.SagaEventProcessor;
import org.springframework.stereotype.Component;

@Component
public class AccountCreditedProcessor implements SagaEventProcessor<AccountCredited> {

    @Override
    public Class<AccountCredited> eventType() {
        return AccountCredited.class;
    }

    @Override
    public void process(AccountCredited event) {
        throw new UnsupportedOperationException("Saga orchestration is not implemented");
    }
}
