package com.example.transaction.messaging.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "transaction.messaging")
public class TransactionMessagingProperties {

    private String fraudExchange;
    private String accountExchange;
    private String notificationExchange;
    private String notificationTransferCompletedRoutingKey;
    private String notificationTransferFailedRoutingKey;
    private long notificationOutboxPollIntervalMs;
    private long notificationOutboxInitialRetryMs;
    private long notificationOutboxMaxRetryMs;
    private long notificationOutboxClaimLeaseMs;

    private String fraudAnalysisCompletedQueue;
    private String accountDebitCompletedQueue;
    private String accountDebitFailedQueue;
    private String accountCreditCompletedQueue;
    private String accountCreditFailedQueue;
    private String accountDebitReversedQueue;
    private String accountDebitReversalFailedQueue;

    private String fraudAnalysisRequestedRoutingKey;
    private String fraudAnalysisCompletedRoutingKey;
    private String accountDebitRequestedRoutingKey;
    private String accountCreditRequestedRoutingKey;
    private String accountDebitReversalRequestedRoutingKey;
    private String accountDebitCompletedRoutingKey;
    private String accountDebitFailedRoutingKey;
    private String accountCreditCompletedRoutingKey;
    private String accountCreditFailedRoutingKey;
    private String accountDebitReversedRoutingKey;
    private String accountDebitReversalFailedRoutingKey;

    private String fraudAnalysisCompletedDlq;
    private String accountDebitCompletedDlq;
    private String accountDebitFailedDlq;
    private String accountCreditCompletedDlq;
    private String accountCreditFailedDlq;
    private String accountDebitReversedDlq;
    private String accountDebitReversalFailedDlq;
}
