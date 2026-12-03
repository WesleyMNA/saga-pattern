package com.example.fraud.messaging;

import com.example.fraud.event.FraudAnalysisCompleted;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
public class FraudAnalysisProducer {

    private static final long CONFIRM_TIMEOUT_SECONDS = 10;

    private final RabbitTemplate rabbitTemplate;

    public void publish(FraudAnalysisCompleted event) {
        var correlationData = new CorrelationData(UUID.randomUUID().toString());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.FRAUD_EXCHANGE,
                RabbitMQConfig.FRAUD_ANALYSIS_COMPLETED_ROUTING_KEY,
                event,
                correlationData
        );
        try {
            var confirm = correlationData.getFuture()
                    .get(CONFIRM_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!confirm.ack()) {
                throw new IllegalStateException("RabbitMQ did not confirm fraud analysis event publication");
            }
            if (correlationData.getReturned() != null) {
                throw new IllegalStateException("Fraud analysis event was not routed to a queue");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while awaiting RabbitMQ publisher confirmation", exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw new IllegalStateException("Could not confirm fraud analysis event publication", exception);
        }
    }
}
