package com.example.transaction.saga.processor;

import com.example.transaction.messaging.event.AccountDebitFailed;
import com.example.transaction.saga.SagaEventProcessor;
import org.springframework.stereotype.Component;

@Component
public class AccountDebitFailedProcessor implements SagaEventProcessor<AccountDebitFailed> {

    @Override
    public Class<AccountDebitFailed> eventType() {
        return AccountDebitFailed.class;
    }

    @Override
    public void process(AccountDebitFailed event) {
        throw new UnsupportedOperationException("Saga orchestration is not implemented");
    }
}
