package com.example.transaction.messaging.producer;

import com.example.transaction.messaging.config.TransactionMessagingProperties;
import com.example.transaction.messaging.event.FraudAnalysisRequested;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FraudAnalysisProducer {

    private final ConfirmedMessagePublisher messagePublisher;
    private final TransactionMessagingProperties properties;

    public void requestFraudAnalysis(FraudAnalysisRequested event) {
        messagePublisher.publish(
                properties.getFraudExchange(),
                properties.getFraudAnalysisRequestedRoutingKey(),
                event,
                event.transferId(),
                event.correlationId(),
                null
        );
    }
}
