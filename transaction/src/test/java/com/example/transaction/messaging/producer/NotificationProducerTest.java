package com.example.transaction.messaging.producer;

import com.example.transaction.entity.BankTransfer;
import com.example.transaction.entity.NotificationOutboxEvent;
import com.example.transaction.enums.TransferStatus;
import com.example.transaction.messaging.config.TransactionMessagingProperties;
import com.example.transaction.repository.NotificationOutboxEventRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NotificationProducerTest {

    private final NotificationOutboxEventRepository repository = mock(NotificationOutboxEventRepository.class);
    private final TransactionMessagingProperties properties = new TransactionMessagingProperties();
    private final NotificationProducer producer = new NotificationProducer(repository, properties);

    @Test
    void createsCompletedEventWithNotificationDestination() {
        properties.setNotificationExchange("notification.exchange");
        properties.setNotificationTransferCompletedRoutingKey("notification.transfer.completed");
        BankTransfer transfer = transfer();
        UUID correlationId = UUID.randomUUID();
        when(repository.saveAndFlush(any(NotificationOutboxEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        producer.publishTransferCompleted(transfer, correlationId);

        var event = org.mockito.ArgumentCaptor.forClass(NotificationOutboxEvent.class);
        org.mockito.Mockito.verify(repository).saveAndFlush(event.capture());
        assertEquals(transfer.getId(), event.getValue().getTransferId());
        assertEquals(correlationId, event.getValue().getCorrelationId());
        assertEquals("source", event.getValue().getSourceAccountNumber());
        assertEquals("destination", event.getValue().getDestinationAccountNumber());
        assertEquals(new BigDecimal("12.50"), event.getValue().getAmount());
        assertEquals("notification.exchange", producer.exchange());
        assertEquals("notification.transfer.completed", producer.completedRoutingKey());
    }

    @Test
    void createsFailedEventWithFailureReason() {
        properties.setNotificationExchange("notification.exchange");
        properties.setNotificationTransferFailedRoutingKey("notification.transfer.failed");
        BankTransfer transfer = transfer();
        transfer.setFailureReason("declined");
        UUID correlationId = UUID.randomUUID();
        when(repository.saveAndFlush(any(NotificationOutboxEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        producer.publishTransferFailed(transfer, correlationId);

        var event = org.mockito.ArgumentCaptor.forClass(NotificationOutboxEvent.class);
        org.mockito.Mockito.verify(repository).saveAndFlush(event.capture());
        assertEquals(transfer.getId(), event.getValue().getTransferId());
        assertEquals(correlationId, event.getValue().getCorrelationId());
        assertEquals("declined", event.getValue().getFailureReason());
        assertEquals("notification.transfer.failed", producer.failedRoutingKey());
    }

    private BankTransfer transfer() {
        BankTransfer transfer = new BankTransfer("source", "destination", new BigDecimal("12.50"),
                TransferStatus.PROCESSING);
        transfer.setId(UUID.randomUUID());
        return transfer;
    }
}
