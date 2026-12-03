package com.example.fraud.messaging;

import com.example.fraud.entity.FraudAnalysis;
import com.example.fraud.event.FraudAnalysisCompleted;
import com.example.fraud.event.FraudAnalysisRequested;
import com.example.fraud.service.FraudAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FraudAnalysisConsumer {

    private final FraudAnalysisService fraudAnalysisService;
    private final FraudAnalysisProducer fraudAnalysisProducer;

    @RabbitListener(
            queues = RabbitMQConfig.FRAUD_ANALYSIS_REQUESTED_QUEUE,
            containerFactory = "fraudRabbitListenerContainerFactory"
    )
    public void consume(FraudAnalysisRequested request) {
        FraudAnalysis analysis = fraudAnalysisService.analyzeTransfer(
                request.transferId(),
                request.sourceAccountNumber(),
                request.destinationAccountNumber(),
                request.amount()
        );
        List<String> reasons = analysis.getReason() == null || analysis.getReason().isBlank()
                ? List.of()
                : Arrays.stream(analysis.getReason().split(","))
                        .toList();

        fraudAnalysisProducer.publish(new FraudAnalysisCompleted(
                analysis.getTransferId(),
                analysis.getStatus(),
                reasons,
                analysis.getCreatedAt()
        ));
    }
}
