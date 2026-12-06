package com.example.transaction.messaging.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
@Slf4j
class ConfirmedMessagePublisher {

    private static final long CONFIRM_TIMEOUT_SECONDS = 10;

    private final RabbitTemplate rabbitTemplate;

    void publish(
            String exchange,
            String routingKey,
            Object event,
            UUID transferId,
            UUID correlationId,
            UUID operationId
    ) {
        String confirmationId = operationId == null ? UUID.randomUUID().toString() : operationId.toString();
        CorrelationData confirmation = new CorrelationData(confirmationId);
        log.info(
                "Publishing message exchange={} routingKey={} transferId={} correlationId={} operationId={}",
                exchange,
                routingKey,
                transferId,
                correlationId,
                operationId
        );

        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, event, confirmation);
            var confirm = confirmation.getFuture().get(CONFIRM_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (confirmation.getReturned() != null) {
                throw new UnroutableMessageException(
                        "RabbitMQ returned message for " + exchange + "/" + routingKey
                );
            }
            if (!confirm.ack()) {
                throw new BrokerNegativeAcknowledgementException(
                        "RabbitMQ did not confirm message publication to " + exchange + "/" + routingKey
                );
            }

            log.info(
                    "Published message exchange={} routingKey={} transferId={} correlationId={} operationId={}",
                    exchange,
                    routingKey,
                    transferId,
                    correlationId,
                    operationId
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            log.error(
                    "Interrupted while awaiting message confirmation transferId={} correlationId={} operationId={}",
                    transferId,
                    correlationId,
                    operationId,
                    exception
            );
            throw new IllegalStateException("Interrupted while awaiting RabbitMQ publisher confirmation", exception);
        } catch (ExecutionException | TimeoutException exception) {
            log.error(
                    "Failed to confirm message publication transferId={} correlationId={} operationId={}",
                    transferId,
                    correlationId,
                    operationId,
                    exception
            );
            throw new IllegalStateException("Could not confirm RabbitMQ message publication", exception);
        } catch (RuntimeException exception) {
            log.error(
                    "Failed to publish message transferId={} correlationId={} operationId={}",
                    transferId,
                    correlationId,
                    operationId,
                    exception
            );
            throw exception;
        }
    }
}
