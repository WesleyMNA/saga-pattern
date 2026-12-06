package com.example.transaction.messaging.producer;

import com.example.transaction.entity.BankTransfer;
import com.example.transaction.entity.NotificationOutboxEvent;
import com.example.transaction.messaging.event.TransferCompletedEvent;
import com.example.transaction.messaging.event.TransferFailedEvent;
import com.example.transaction.messaging.config.TransactionMessagingProperties;
import com.example.transaction.repository.NotificationOutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer {

    private final NotificationOutboxEventRepository outboxRepository;
    private final TransactionMessagingProperties properties;

    public void publishTransferCompleted(BankTransfer transfer, UUID correlationId) {
        TransferCompletedEvent event = new TransferCompletedEvent(
                transfer.getId(),
                correlationId,
                transfer.getSourceAccountNumber(),
                transfer.getDestinationAccountNumber(),
                transfer.getAmount(),
                LocalDateTime.now()
        );
        NotificationOutboxEvent outboxEvent = outboxRepository.saveAndFlush(
                NotificationOutboxEvent.completed(event, LocalDateTime.now())
        );
        log.info(
                "Queued transfer completion notification transferId={} correlationId={} eventId={}",
                event.transferId(),
                event.correlationId(),
                outboxEvent.getId()
        );
    }

    public void publishTransferFailed(BankTransfer transfer, UUID correlationId) {
        TransferFailedEvent event = new TransferFailedEvent(
                transfer.getId(),
                correlationId,
                transfer.getSourceAccountNumber(),
                transfer.getDestinationAccountNumber(),
                transfer.getAmount(),
                transfer.getFailureReason(),
                LocalDateTime.now()
        );
        NotificationOutboxEvent outboxEvent = outboxRepository.saveAndFlush(
                NotificationOutboxEvent.failed(event, LocalDateTime.now())
        );
        log.info(
                "Queued transfer failure notification transferId={} correlationId={} eventId={}",
                event.transferId(),
                event.correlationId(),
                outboxEvent.getId()
        );
    }

    String exchange() {
        return properties.getNotificationExchange();
    }

    String completedRoutingKey() {
        return properties.getNotificationTransferCompletedRoutingKey();
    }

    String failedRoutingKey() {
        return properties.getNotificationTransferFailedRoutingKey();
    }
}
