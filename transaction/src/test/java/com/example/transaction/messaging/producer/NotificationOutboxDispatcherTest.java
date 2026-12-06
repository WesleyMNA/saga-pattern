package com.example.transaction.messaging.producer;

import com.example.transaction.enums.NotificationOutboxEventType;
import com.example.transaction.messaging.event.TransferCompletedEvent;
import com.example.transaction.messaging.event.TransferFailedEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationOutboxDispatcherTest {

    private final NotificationOutboxService outboxService = mock(NotificationOutboxService.class);
    private final ConfirmedMessagePublisher messagePublisher = mock(ConfirmedMessagePublisher.class);
    private final NotificationProducer notificationProducer = mock(NotificationProducer.class);
    private final NotificationOutboxDispatcher dispatcher = new NotificationOutboxDispatcher(
            outboxService,
            messagePublisher,
            notificationProducer
    );

    @Test
    void publishesCompletedEventAndMarksItPublishedAfterConfirmation() {
        ClaimedNotificationEvent event = completedEvent();
        when(outboxService.claimNext()).thenReturn(Optional.of(event));
        when(notificationProducer.exchange()).thenReturn("notification.exchange");
        when(notificationProducer.completedRoutingKey()).thenReturn("notification.transfer.completed");

        dispatcher.publishNextPendingEvent();

        verify(messagePublisher).publish(
                eq("notification.exchange"),
                eq("notification.transfer.completed"),
                isA(TransferCompletedEvent.class),
                eq(event.transferId()),
                eq(event.correlationId()),
                eq(event.id())
        );
        verify(outboxService).markPublished(event.id());
        verify(outboxService, never()).recordFailure(eq(event.id()), isA(RuntimeException.class));
    }

    @Test
    void publishesFailedEventToFailedRoutingKey() {
        ClaimedNotificationEvent event = new ClaimedNotificationEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                NotificationOutboxEventType.TRANSFER_FAILED,
                "source",
                "destination",
                new BigDecimal("12.50"),
                "declined",
                LocalDateTime.now(),
                1
        );
        when(outboxService.claimNext()).thenReturn(Optional.of(event));
        when(notificationProducer.exchange()).thenReturn("notification.exchange");
        when(notificationProducer.failedRoutingKey()).thenReturn("notification.transfer.failed");

        dispatcher.publishNextPendingEvent();

        verify(messagePublisher).publish(
                eq("notification.exchange"),
                eq("notification.transfer.failed"),
                isA(TransferFailedEvent.class),
                eq(event.transferId()),
                eq(event.correlationId()),
                eq(event.id())
        );
        verify(outboxService).markPublished(event.id());
    }

    @Test
    void recordsPublicationFailureAndLeavesEventPendingForRetry() {
        ClaimedNotificationEvent event = completedEvent();
        RuntimeException failure = new IllegalStateException("broker unavailable");
        when(outboxService.claimNext()).thenReturn(Optional.of(event));
        when(notificationProducer.exchange()).thenReturn("notification.exchange");
        when(notificationProducer.completedRoutingKey()).thenReturn("notification.transfer.completed");
        org.mockito.Mockito.doThrow(failure).when(messagePublisher).publish(
                eq("notification.exchange"),
                eq("notification.transfer.completed"),
                isA(TransferCompletedEvent.class),
                eq(event.transferId()),
                eq(event.correlationId()),
                eq(event.id())
        );

        assertThrows(RuntimeException.class, dispatcher::publishNextPendingEvent);

        verify(outboxService).recordFailure(event.id(), failure);
        verify(outboxService, never()).markPublished(event.id());
    }

    @Test
    void doesNothingWhenThereAreNoPendingEvents() {
        when(outboxService.claimNext()).thenReturn(Optional.empty());

        dispatcher.publishNextPendingEvent();

        verify(messagePublisher, never()).publish(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()
        );
    }

    private ClaimedNotificationEvent completedEvent() {
        return new ClaimedNotificationEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                NotificationOutboxEventType.TRANSFER_COMPLETED,
                "source",
                "destination",
                new BigDecimal("12.50"),
                null,
                LocalDateTime.now(),
                1
        );
    }
}
