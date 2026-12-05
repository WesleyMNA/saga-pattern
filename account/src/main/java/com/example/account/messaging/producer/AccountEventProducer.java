package com.example.account.messaging.producer;

import com.example.account.messaging.event.AccountCreditFailed;
import com.example.account.messaging.event.AccountCredited;
import com.example.account.messaging.event.AccountDebitFailed;
import com.example.account.messaging.event.AccountDebitReversalFailed;
import com.example.account.messaging.event.AccountDebitReversed;
import com.example.account.messaging.event.AccountDebited;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AccountEventProducer {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String debitCompletedRoutingKey;
    private final String debitFailedRoutingKey;
    private final String creditCompletedRoutingKey;
    private final String creditFailedRoutingKey;
    private final String debitReversedRoutingKey;
    private final String debitReversalFailedRoutingKey;

    public AccountEventProducer(
            RabbitTemplate rabbitTemplate,
            @Value("${account.messaging.exchange}") String exchange,
            @Value("${account.messaging.debit-completed-routing-key}") String debitCompletedRoutingKey,
            @Value("${account.messaging.debit-failed-routing-key}") String debitFailedRoutingKey,
            @Value("${account.messaging.credit-completed-routing-key}") String creditCompletedRoutingKey,
            @Value("${account.messaging.credit-failed-routing-key}") String creditFailedRoutingKey,
            @Value("${account.messaging.debit-reversed-routing-key}") String debitReversedRoutingKey,
            @Value("${account.messaging.debit-reversal-failed-routing-key}") String debitReversalFailedRoutingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.debitCompletedRoutingKey = debitCompletedRoutingKey;
        this.debitFailedRoutingKey = debitFailedRoutingKey;
        this.creditCompletedRoutingKey = creditCompletedRoutingKey;
        this.creditFailedRoutingKey = creditFailedRoutingKey;
        this.debitReversedRoutingKey = debitReversedRoutingKey;
        this.debitReversalFailedRoutingKey = debitReversalFailedRoutingKey;
    }

    public void publish(AccountDebited event) {
        publish(debitCompletedRoutingKey, event);
    }

    public void publish(AccountDebitFailed event) {
        publish(debitFailedRoutingKey, event);
    }

    public void publish(AccountCredited event) {
        publish(creditCompletedRoutingKey, event);
    }

    public void publish(AccountCreditFailed event) {
        publish(creditFailedRoutingKey, event);
    }

    public void publish(AccountDebitReversed event) {
        publish(debitReversedRoutingKey, event);
    }

    public void publish(AccountDebitReversalFailed event) {
        publish(debitReversalFailedRoutingKey, event);
    }

    private void publish(String routingKey, Object event) {
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
    }
}
