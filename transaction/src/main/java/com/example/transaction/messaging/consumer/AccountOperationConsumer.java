package com.example.transaction.messaging.consumer;

import com.example.transaction.messaging.event.AccountCreditFailed;
import com.example.transaction.messaging.event.AccountCredited;
import com.example.transaction.messaging.event.AccountDebitFailed;
import com.example.transaction.messaging.event.AccountDebitReversalFailed;
import com.example.transaction.messaging.event.AccountDebitReversed;
import com.example.transaction.messaging.event.AccountDebited;
import com.example.transaction.saga.SagaOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AccountOperationConsumer {

    private final SagaOrchestrator sagaOrchestrator;

    @RabbitListener(
            queues = "${transaction.messaging.account-debit-completed-queue}",
            containerFactory = "transactionRabbitListenerContainerFactory"
    )
    public void consumeAccountDebited(AccountDebited event) {
        log.info(
                "Received account debit result transferId={} correlationId={}",
                event.transferId(),
                event.correlationId()
        );
        sagaOrchestrator.handleAccountDebited(event);
    }

    @RabbitListener(
            queues = "${transaction.messaging.account-debit-failed-queue}",
            containerFactory = "transactionRabbitListenerContainerFactory"
    )
    public void consumeAccountDebitFailed(AccountDebitFailed event) {
        log.info(
                "Received account debit failure transferId={} correlationId={}",
                event.transferId(),
                event.correlationId()
        );
        sagaOrchestrator.handleAccountDebitFailed(event);
    }

    @RabbitListener(
            queues = "${transaction.messaging.account-credit-completed-queue}",
            containerFactory = "transactionRabbitListenerContainerFactory"
    )
    public void consumeAccountCredited(AccountCredited event) {
        log.info(
                "Received account credit result transferId={} correlationId={}",
                event.transferId(),
                event.correlationId()
        );
        sagaOrchestrator.handleAccountCredited(event);
    }

    @RabbitListener(
            queues = "${transaction.messaging.account-credit-failed-queue}",
            containerFactory = "transactionRabbitListenerContainerFactory"
    )
    public void consumeAccountCreditFailed(AccountCreditFailed event) {
        log.info(
                "Received account credit failure transferId={} correlationId={}",
                event.transferId(),
                event.correlationId()
        );
        sagaOrchestrator.handleAccountCreditFailed(event);
    }

    @RabbitListener(
            queues = "${transaction.messaging.account-debit-reversed-queue}",
            containerFactory = "transactionRabbitListenerContainerFactory"
    )
    public void consumeAccountDebitReversed(AccountDebitReversed event) {
        log.info(
                "Received account debit reversal result transferId={} correlationId={}",
                event.transferId(),
                event.correlationId()
        );
        sagaOrchestrator.handleAccountDebitReversed(event);
    }

    @RabbitListener(
            queues = "${transaction.messaging.account-debit-reversal-failed-queue}",
            containerFactory = "transactionRabbitListenerContainerFactory"
    )
    public void consumeAccountDebitReversalFailed(AccountDebitReversalFailed event) {
        log.info(
                "Received account debit reversal failure transferId={} correlationId={}",
                event.transferId(),
                event.correlationId()
        );
        sagaOrchestrator.handleAccountDebitReversalFailed(event);
    }
}
