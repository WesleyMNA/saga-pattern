package com.example.account.messaging.consumer;

import com.example.account.messaging.event.CreditAccountRequested;
import com.example.account.messaging.event.DebitAccountRequested;
import com.example.account.messaging.event.ReverseDebitRequested;
import com.example.account.service.AccountOperationMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AccountOperationConsumer {

    private final AccountOperationMessageService operationMessageService;

    @RabbitListener(
            queues = "${account.messaging.debit-requested-queue}",
            containerFactory = "accountRabbitListenerContainerFactory"
    )
    public void consumeDebit(DebitAccountRequested command) {
        log.info(
                "Received debit command transferId={} correlationId={} operationId={}",
                command.transferId(),
                command.correlationId(),
                command.operationId()
        );
        operationMessageService.debit(command);
    }

    @RabbitListener(
            queues = "${account.messaging.credit-requested-queue}",
            containerFactory = "accountRabbitListenerContainerFactory"
    )
    public void consumeCredit(CreditAccountRequested command) {
        log.info(
                "Received credit command transferId={} correlationId={} operationId={}",
                command.transferId(),
                command.correlationId(),
                command.operationId()
        );
        operationMessageService.credit(command);
    }

    @RabbitListener(
            queues = "${account.messaging.debit-reversal-requested-queue}",
            containerFactory = "accountRabbitListenerContainerFactory"
    )
    public void consumeDebitReversal(ReverseDebitRequested command) {
        log.info(
                "Received debit reversal command transferId={} correlationId={} operationId={}",
                command.transferId(),
                command.correlationId(),
                command.operationId()
        );
        operationMessageService.reverseDebit(command);
    }
}
