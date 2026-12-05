package com.example.transaction.messaging.producer;

import com.example.transaction.messaging.config.RabbitMQConfig;
import com.example.transaction.messaging.event.CreditAccountRequested;
import com.example.transaction.messaging.event.DebitAccountRequested;
import com.example.transaction.messaging.event.ReverseDebitRequested;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AccountOperationProducer {

    private static final String ACCOUNT_DEBIT_REQUESTED_ROUTING_KEY = "account.debit.requested";
    private static final String ACCOUNT_CREDIT_REQUESTED_ROUTING_KEY = "account.credit.requested";
    private static final String ACCOUNT_DEBIT_REVERSE_REQUESTED_ROUTING_KEY = "account.debit.reverse.requested";

    private final ConfirmedMessagePublisher messagePublisher;

    public void requestDebit(DebitAccountRequested event) {
        publish(
                ACCOUNT_DEBIT_REQUESTED_ROUTING_KEY,
                event,
                event.transferId(),
                event.correlationId(),
                event.operationId()
        );
    }

    public void requestCredit(CreditAccountRequested event) {
        publish(
                ACCOUNT_CREDIT_REQUESTED_ROUTING_KEY,
                event,
                event.transferId(),
                event.correlationId(),
                event.operationId()
        );
    }

    public void requestDebitReversal(ReverseDebitRequested event) {
        publish(
                ACCOUNT_DEBIT_REVERSE_REQUESTED_ROUTING_KEY,
                event,
                event.transferId(),
                event.correlationId(),
                event.operationId()
        );
    }

    private void publish(String routingKey, Object event, UUID transferId, UUID correlationId, UUID operationId) {
        messagePublisher.publish(
                RabbitMQConfig.ACCOUNT_EXCHANGE,
                routingKey,
                event,
                transferId,
                correlationId,
                operationId
        );
    }
}
