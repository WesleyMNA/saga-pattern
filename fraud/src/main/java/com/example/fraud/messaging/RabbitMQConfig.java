package com.example.fraud.messaging;

import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.config.StatelessRetryOperationsInterceptor;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String FRAUD_EXCHANGE = "fraud.exchange";
    public static final String FRAUD_ANALYSIS_REQUESTED_QUEUE = "fraud.analysis.requested.queue";
    public static final String FRAUD_ANALYSIS_REQUESTED_ROUTING_KEY = "fraud.analysis.requested";
    public static final String FRAUD_ANALYSIS_COMPLETED_ROUTING_KEY = "fraud.analysis.completed";
    public static final String FRAUD_ANALYSIS_REQUESTED_DLQ = "fraud.analysis.requested.dlq";
    public static final String FRAUD_ANALYSIS_REQUESTED_DLQ_ROUTING_KEY =
            "fraud.analysis.requested.dlq";

    @Bean
    DirectExchange fraudExchange() {
        return new DirectExchange(FRAUD_EXCHANGE);
    }

    @Bean
    Queue fraudAnalysisRequestedQueue() {
        return QueueBuilder.durable(FRAUD_ANALYSIS_REQUESTED_QUEUE)
                .deadLetterExchange(FRAUD_EXCHANGE)
                .deadLetterRoutingKey(FRAUD_ANALYSIS_REQUESTED_DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    Queue fraudAnalysisRequestedDeadLetterQueue() {
        return QueueBuilder.durable(FRAUD_ANALYSIS_REQUESTED_DLQ).build();
    }

    @Bean
    Binding fraudAnalysisRequestedBinding(
            @Qualifier("fraudAnalysisRequestedQueue") Queue fraudAnalysisRequestedQueue,
            DirectExchange fraudExchange
    ) {
        return BindingBuilder.bind(fraudAnalysisRequestedQueue)
                .to(fraudExchange)
                .with(FRAUD_ANALYSIS_REQUESTED_ROUTING_KEY);
    }

    @Bean
    Binding fraudAnalysisRequestedDeadLetterBinding(
            @Qualifier("fraudAnalysisRequestedDeadLetterQueue") Queue fraudAnalysisRequestedDeadLetterQueue,
            DirectExchange fraudExchange
    ) {
        return BindingBuilder.bind(fraudAnalysisRequestedDeadLetterQueue)
                .to(fraudExchange)
                .with(FRAUD_ANALYSIS_REQUESTED_DLQ_ROUTING_KEY);
    }

    @Bean
    MessageConverter fraudMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    StatelessRetryOperationsInterceptor fraudListenerRetryInterceptor() {
        return RetryInterceptorBuilder.stateless()
                .maxRetries(2)
                .backOffOptions(1_000, 2.0, 5_000)
                .recoverer(new RejectAndDontRequeueRecoverer())
                .build();
    }

    @Bean
    SimpleRabbitListenerContainerFactory fraudRabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter fraudMessageConverter,
            StatelessRetryOperationsInterceptor fraudListenerRetryInterceptor
    ) {
        var factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(fraudMessageConverter);
        factory.setAcknowledgeMode(AcknowledgeMode.AUTO);
        factory.setAdviceChain(fraudListenerRetryInterceptor);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}
