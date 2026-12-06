package com.example.transaction.messaging.producer;

import com.example.transaction.enums.NotificationOutboxEventType;
import com.example.transaction.messaging.event.TransferCompletedEvent;
import com.example.transaction.messaging.event.TransferFailedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationOutboxDispatcher {

    private final NotificationOutboxService outboxService;
    private final ConfirmedMessagePublisher messagePublisher;
    private final NotificationProducer notificationProducer;

    @Scheduled(fixedDelayString = "${transaction.messaging.notification-outbox-poll-interval-ms:1000}")
    public void publishNextPendingEvent() {
        outboxService.claimNext().ifPresent(this::publish);
    }

    private void publish(ClaimedNotificationEvent event) {
        try {
            if (event.eventType() == NotificationOutboxEventType.TRANSFER_COMPLETED) {
                TransferCompletedEvent message = new TransferCompletedEvent(
                        event.transferId(),
                        event.correlationId(),
                        event.sourceAccountNumber(),
                        event.destinationAccountNumber(),
                        event.amount(),
                        event.occurredAt()
                );
                messagePublisher.publish(
                        notificationProducer.exchange(),
                        notificationProducer.completedRoutingKey(),
                        message,
                        event.transferId(),
                        event.correlationId(),
                        event.id()
                );
            } else {
                TransferFailedEvent message = new TransferFailedEvent(
                        event.transferId(),
                        event.correlationId(),
                        event.sourceAccountNumber(),
                        event.destinationAccountNumber(),
                        event.amount(),
                        event.failureReason(),
                        event.occurredAt()
                );
                messagePublisher.publish(
                        notificationProducer.exchange(),
                        notificationProducer.failedRoutingKey(),
                        message,
                        event.transferId(),
                        event.correlationId(),
                        event.id()
                );
            }
            outboxService.markPublished(event.id());
        } catch (RuntimeException failure) {
            recordAndLogFailure(event, failure);
            throw failure;
        }
    }

    private void recordAndLogFailure(ClaimedNotificationEvent event, RuntimeException failure) {
        try {
            outboxService.recordFailure(event.id(), failure);
        } catch (RuntimeException persistenceFailure) {
            failure.addSuppressed(persistenceFailure);
        }

        if (failure instanceof UnroutableMessageException) {
            log.error(
                    "Notification event was returned as unroutable transferId={} correlationId={} eventId={}",
                    event.transferId(),
                    event.correlationId(),
                    event.id(),
                    failure
            );
        } else if (failure instanceof BrokerNegativeAcknowledgementException) {
            log.error(
                    "RabbitMQ negatively acknowledged notification transferId={} correlationId={} eventId={}",
                    event.transferId(),
                    event.correlationId(),
                    event.id(),
                    failure
            );
        } else {
            log.warn(
                    "Temporary notification publication failure; will retry transferId={} correlationId={} "
                            + "eventId={} attempt={}",
                    event.transferId(),
                    event.correlationId(),
                    event.id(),
                    event.attempts(),
                    failure
            );
        }
    }
}
