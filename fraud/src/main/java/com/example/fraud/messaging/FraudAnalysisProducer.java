package com.example.fraud.messaging;

import com.example.fraud.event.FraudAnalysisCompleted;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@Slf4j
public class FraudAnalysisProducer {

    private static final long CONFIRM_TIMEOUT_SECONDS = 10;

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public FraudAnalysisProducer(
            RabbitTemplate rabbitTemplate,
            @Value("${fraud.messaging.exchange}") String exchange,
            @Value("${fraud.messaging.analysis-completed-routing-key}") String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void publish(FraudAnalysisCompleted event) {
        log.info(
                "Publishing fraud analysis result transferId={} status={} reason={}",
                event.transferId(),
                event.status(),
                event.reasons()
        );
        var correlationData = new CorrelationData(UUID.randomUUID().toString());
        try {
            rabbitTemplate.convertAndSend(
                    exchange,
                    routingKey,
                    event,
                    correlationData
            );
            var confirm = correlationData.getFuture()
                    .get(CONFIRM_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!confirm.ack()) {
                throw new IllegalStateException("RabbitMQ did not confirm fraud analysis event publication");
            }
            if (correlationData.getReturned() != null) {
                throw new IllegalStateException("Fraud analysis event was not routed to a queue");
            }
            log.info("Published fraud analysis result transferId={}", event.transferId());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while publishing fraud analysis result transferId={}", event.transferId(), exception);
            throw new IllegalStateException("Interrupted while awaiting RabbitMQ publisher confirmation", exception);
        } catch (ExecutionException | TimeoutException exception) {
            log.error("Failed to confirm fraud analysis publication transferId={}", event.transferId(), exception);
            throw new IllegalStateException("Could not confirm fraud analysis event publication", exception);
        } catch (RuntimeException exception) {
            log.error("Failed to publish fraud analysis result transferId={}", event.transferId(), exception);
            throw exception;
        }
    }
}
