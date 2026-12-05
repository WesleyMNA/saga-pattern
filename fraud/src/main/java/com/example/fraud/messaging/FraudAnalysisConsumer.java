package com.example.fraud.messaging;

import com.example.fraud.entity.FraudAnalysis;
import com.example.fraud.event.FraudAnalysisCompleted;
import com.example.fraud.event.FraudAnalysisRequested;
import com.example.fraud.service.FraudAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class FraudAnalysisConsumer {

    private final FraudAnalysisService fraudAnalysisService;
    private final FraudAnalysisProducer fraudAnalysisProducer;

    @RabbitListener(
            queues = "${fraud.messaging.analysis-requested-queue}",
            containerFactory = "fraudRabbitListenerContainerFactory"
    )
    public void consume(FraudAnalysisRequested request) {
        log.info("Received fraud analysis request transferId={}", request.transferId());
        log.info("Starting fraud analysis processing transferId={}", request.transferId());

        try {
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
                    request.correlationId(),
                    analysis.getStatus().name(),
                    reasons,
                    analysis.getCreatedAt()
            ));
            log.info(
                    "Completed fraud analysis processing transferId={} status={}",
                    analysis.getTransferId(),
                    analysis.getStatus()
            );
        } catch (RuntimeException exception) {
            log.warn(
                    "Fraud analysis processing failed; message will be retried or rejected transferId={} cause={}",
                    request.transferId(),
                    exception.getClass().getSimpleName()
            );
            throw exception;
        }
    }
}
