package com.example.transaction.messaging.consumer;

import com.example.transaction.messaging.config.RabbitMQConfig;
import com.example.transaction.messaging.event.FraudAnalysisCompleted;
import com.example.transaction.saga.SagaOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class FraudAnalysisConsumer {

    private final SagaOrchestrator sagaOrchestrator;

    @RabbitListener(
            queues = RabbitMQConfig.FRAUD_ANALYSIS_COMPLETED_QUEUE,
            containerFactory = "transactionRabbitListenerContainerFactory"
    )
    public void consume(FraudAnalysisCompleted event) {
        log.info(
                "Received fraud analysis result transferId={} correlationId={}",
                event.transferId(),
                event.correlationId()
        );
        sagaOrchestrator.handleFraudAnalysisCompleted(event);
    }
}
