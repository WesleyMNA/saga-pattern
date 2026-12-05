package com.example.transaction.messaging.producer;

import com.example.transaction.messaging.config.RabbitMQConfig;
import com.example.transaction.messaging.event.FraudAnalysisRequested;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FraudAnalysisProducer {

    private static final String FRAUD_ANALYSIS_REQUESTED_ROUTING_KEY = "fraud.analysis.requested";

    private final ConfirmedMessagePublisher messagePublisher;

    public void requestFraudAnalysis(FraudAnalysisRequested event) {
        messagePublisher.publish(
                RabbitMQConfig.FRAUD_EXCHANGE,
                FRAUD_ANALYSIS_REQUESTED_ROUTING_KEY,
                event,
                event.transferId(),
                event.correlationId(),
                null
        );
    }
}
