package com.example.transaction.messaging.producer;

import com.example.transaction.messaging.config.TransactionMessagingProperties;
import com.example.transaction.messaging.event.CreditAccountRequested;
import com.example.transaction.messaging.event.DebitAccountRequested;
import com.example.transaction.messaging.event.ReverseDebitRequested;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AccountOperationProducer {

    private final ConfirmedMessagePublisher messagePublisher;
    private final TransactionMessagingProperties properties;

    public void requestDebit(DebitAccountRequested event) {
        publish(
                properties.getAccountDebitRequestedRoutingKey(),
                event,
                event.transferId(),
                event.correlationId(),
                event.operationId()
        );
    }

    public void requestCredit(CreditAccountRequested event) {
        publish(
                properties.getAccountCreditRequestedRoutingKey(),
                event,
                event.transferId(),
                event.correlationId(),
                event.operationId()
        );
    }

    public void requestDebitReversal(ReverseDebitRequested event) {
        publish(
                properties.getAccountDebitReversalRequestedRoutingKey(),
                event,
                event.transferId(),
                event.correlationId(),
                event.operationId()
        );
    }

    private void publish(String routingKey, Object event, UUID transferId, UUID correlationId, UUID operationId) {
        messagePublisher.publish(
                properties.getAccountExchange(),
                routingKey,
                event,
                transferId,
                correlationId,
                operationId
        );
    }
}
