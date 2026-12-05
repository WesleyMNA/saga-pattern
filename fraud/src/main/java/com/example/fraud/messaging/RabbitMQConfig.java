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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    DirectExchange fraudExchange(@Value("${fraud.messaging.exchange}") String exchangeName) {
        return new DirectExchange(exchangeName);
    }

    @Bean
    Queue fraudAnalysisRequestedQueue(
            @Value("${fraud.messaging.analysis-requested-queue}") String queueName,
            @Value("${fraud.messaging.exchange}") String exchangeName,
            @Value("${fraud.messaging.analysis-requested-dlq}") String deadLetterRoutingKey
    ) {
        return QueueBuilder.durable(queueName)
                .deadLetterExchange(exchangeName)
                .deadLetterRoutingKey(deadLetterRoutingKey)
                .build();
    }

    @Bean
    Queue fraudAnalysisRequestedDeadLetterQueue(
            @Value("${fraud.messaging.analysis-requested-dlq}") String queueName
    ) {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    Binding fraudAnalysisRequestedBinding(
            @Qualifier("fraudAnalysisRequestedQueue") Queue fraudAnalysisRequestedQueue,
            DirectExchange fraudExchange,
            @Value("${fraud.messaging.analysis-requested-routing-key}") String routingKey
    ) {
        return BindingBuilder.bind(fraudAnalysisRequestedQueue)
                .to(fraudExchange)
                .with(routingKey);
    }

    @Bean
    Binding fraudAnalysisRequestedDeadLetterBinding(
            @Qualifier("fraudAnalysisRequestedDeadLetterQueue") Queue deadLetterQueue,
            DirectExchange fraudExchange,
            @Value("${fraud.messaging.analysis-requested-dlq}") String routingKey
    ) {
        return BindingBuilder.bind(deadLetterQueue)
                .to(fraudExchange)
                .with(routingKey);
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
