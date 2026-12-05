package com.example.account.messaging.config;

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
    DirectExchange accountExchange(@Value("${account.messaging.exchange}") String exchangeName) {
        return new DirectExchange(exchangeName);
    }

    @Bean
    Queue debitRequestedQueue(
            @Value("${account.messaging.debit-requested-queue}") String queueName,
            @Value("${account.messaging.exchange}") String exchangeName,
            @Value("${account.messaging.debit-requested-dlq}") String deadLetterRoutingKey
    ) {
        return commandQueue(queueName, exchangeName, deadLetterRoutingKey);
    }

    @Bean
    Queue creditRequestedQueue(
            @Value("${account.messaging.credit-requested-queue}") String queueName,
            @Value("${account.messaging.exchange}") String exchangeName,
            @Value("${account.messaging.credit-requested-dlq}") String deadLetterRoutingKey
    ) {
        return commandQueue(queueName, exchangeName, deadLetterRoutingKey);
    }

    @Bean
    Queue debitReversalRequestedQueue(
            @Value("${account.messaging.debit-reversal-requested-queue}") String queueName,
            @Value("${account.messaging.exchange}") String exchangeName,
            @Value("${account.messaging.debit-reversal-requested-dlq}") String deadLetterRoutingKey
    ) {
        return commandQueue(queueName, exchangeName, deadLetterRoutingKey);
    }

    @Bean
    Queue debitRequestedDeadLetterQueue(@Value("${account.messaging.debit-requested-dlq}") String queueName) {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    Queue creditRequestedDeadLetterQueue(@Value("${account.messaging.credit-requested-dlq}") String queueName) {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    Queue debitReversalRequestedDeadLetterQueue(
            @Value("${account.messaging.debit-reversal-requested-dlq}") String queueName
    ) {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    Binding debitRequestedBinding(
            @Qualifier("debitRequestedQueue") Queue queue,
            DirectExchange accountExchange,
            @Value("${account.messaging.debit-requested-routing-key}") String routingKey
    ) {
        return BindingBuilder.bind(queue).to(accountExchange).with(routingKey);
    }

    @Bean
    Binding creditRequestedBinding(
            @Qualifier("creditRequestedQueue") Queue queue,
            DirectExchange accountExchange,
            @Value("${account.messaging.credit-requested-routing-key}") String routingKey
    ) {
        return BindingBuilder.bind(queue).to(accountExchange).with(routingKey);
    }

    @Bean
    Binding debitReversalRequestedBinding(
            @Qualifier("debitReversalRequestedQueue") Queue queue,
            DirectExchange accountExchange,
            @Value("${account.messaging.debit-reversal-requested-routing-key}") String routingKey
    ) {
        return BindingBuilder.bind(queue).to(accountExchange).with(routingKey);
    }

    @Bean
    Binding debitRequestedDeadLetterBinding(
            @Qualifier("debitRequestedDeadLetterQueue") Queue queue,
            DirectExchange accountExchange,
            @Value("${account.messaging.debit-requested-dlq}") String routingKey
    ) {
        return BindingBuilder.bind(queue).to(accountExchange).with(routingKey);
    }

    @Bean
    Binding creditRequestedDeadLetterBinding(
            @Qualifier("creditRequestedDeadLetterQueue") Queue queue,
            DirectExchange accountExchange,
            @Value("${account.messaging.credit-requested-dlq}") String routingKey
    ) {
        return BindingBuilder.bind(queue).to(accountExchange).with(routingKey);
    }

    @Bean
    Binding debitReversalRequestedDeadLetterBinding(
            @Qualifier("debitReversalRequestedDeadLetterQueue") Queue queue,
            DirectExchange accountExchange,
            @Value("${account.messaging.debit-reversal-requested-dlq}") String routingKey
    ) {
        return BindingBuilder.bind(queue).to(accountExchange).with(routingKey);
    }

    @Bean
    MessageConverter accountMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    StatelessRetryOperationsInterceptor accountListenerRetryInterceptor() {
        return RetryInterceptorBuilder.stateless()
                .maxRetries(2)
                .backOffOptions(1_000, 2.0, 5_000)
                .recoverer(new RejectAndDontRequeueRecoverer())
                .build();
    }

    @Bean
    SimpleRabbitListenerContainerFactory accountRabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter accountMessageConverter,
            StatelessRetryOperationsInterceptor accountListenerRetryInterceptor
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(accountMessageConverter);
        factory.setAcknowledgeMode(AcknowledgeMode.AUTO);
        factory.setAdviceChain(accountListenerRetryInterceptor);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }

    private Queue commandQueue(String queueName, String exchangeName, String deadLetterRoutingKey) {
        return QueueBuilder.durable(queueName)
                .deadLetterExchange(exchangeName)
                .deadLetterRoutingKey(deadLetterRoutingKey)
                .build();
    }
}
