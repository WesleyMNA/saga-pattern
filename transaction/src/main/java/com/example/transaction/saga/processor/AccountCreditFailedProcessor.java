package com.example.transaction.saga.processor;

import com.example.transaction.messaging.event.AccountCreditFailed;
import com.example.transaction.saga.SagaEventProcessor;
import org.springframework.stereotype.Component;

@Component
public class AccountCreditFailedProcessor implements SagaEventProcessor<AccountCreditFailed> {

    @Override
    public Class<AccountCreditFailed> eventType() {
        return AccountCreditFailed.class;
    }

    @Override
    public void process(AccountCreditFailed event) {
        throw new UnsupportedOperationException("Saga orchestration is not implemented");
    }
}
