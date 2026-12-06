package com.example.notification.messaging.config;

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
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
    DirectExchange notificationExchange(@Value("${notification.messaging.exchange}") String exchangeName) {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    DirectExchange notificationDeadLetterExchange(
            @Value("${notification.messaging.dead-letter-exchange}") String exchangeName
    ) {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    Queue transferCompletedQueue(
            @Value("${notification.messaging.transfer-completed-queue}") String queueName,
            @Value("${notification.messaging.dead-letter-exchange}") String deadLetterExchange,
            @Value("${notification.messaging.transfer-completed-dlq-routing-key}") String deadLetterRoutingKey
    ) {
        return QueueBuilder.durable(queueName)
                .deadLetterExchange(deadLetterExchange)
                .deadLetterRoutingKey(deadLetterRoutingKey)
                .build();
    }

    @Bean
    Queue transferFailedQueue(
            @Value("${notification.messaging.transfer-failed-queue}") String queueName,
            @Value("${notification.messaging.dead-letter-exchange}") String deadLetterExchange,
            @Value("${notification.messaging.transfer-failed-dlq-routing-key}") String deadLetterRoutingKey
    ) {
        return QueueBuilder.durable(queueName)
                .deadLetterExchange(deadLetterExchange)
                .deadLetterRoutingKey(deadLetterRoutingKey)
                .build();
    }

    @Bean
    Queue transferCompletedDeadLetterQueue(
            @Value("${notification.messaging.transfer-completed-dlq}") String queueName
    ) {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    Queue transferFailedDeadLetterQueue(
            @Value("${notification.messaging.transfer-failed-dlq}") String queueName
    ) {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    Binding transferCompletedBinding(
            @Qualifier("transferCompletedQueue") Queue queue,
            @Qualifier("notificationExchange") DirectExchange notificationExchange,
            @Value("${notification.messaging.transfer-completed-routing-key}") String routingKey
    ) {
        return BindingBuilder.bind(queue).to(notificationExchange).with(routingKey);
    }

    @Bean
    Binding transferFailedBinding(
            @Qualifier("transferFailedQueue") Queue queue,
            @Qualifier("notificationExchange") DirectExchange notificationExchange,
            @Value("${notification.messaging.transfer-failed-routing-key}") String routingKey
    ) {
        return BindingBuilder.bind(queue).to(notificationExchange).with(routingKey);
    }

    @Bean
    Binding transferCompletedDeadLetterBinding(
            @Qualifier("transferCompletedDeadLetterQueue") Queue queue,
            @Qualifier("notificationDeadLetterExchange") DirectExchange notificationDeadLetterExchange,
            @Value("${notification.messaging.transfer-completed-dlq-routing-key}") String routingKey
    ) {
        return BindingBuilder.bind(queue).to(notificationDeadLetterExchange).with(routingKey);
    }

    @Bean
    Binding transferFailedDeadLetterBinding(
            @Qualifier("transferFailedDeadLetterQueue") Queue queue,
            @Qualifier("notificationDeadLetterExchange") DirectExchange notificationDeadLetterExchange,
            @Value("${notification.messaging.transfer-failed-dlq-routing-key}") String routingKey
    ) {
        return BindingBuilder.bind(queue).to(notificationDeadLetterExchange).with(routingKey);
    }

    @Bean
    MessageConverter notificationMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            MessageConverter notificationMessageConverter
    ) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(notificationMessageConverter);
        rabbitTemplate.setMandatory(true);
        return rabbitTemplate;
    }

    @Bean
    StatelessRetryOperationsInterceptor notificationListenerRetryInterceptor(
            @Value("${notification.messaging.retry.max-retries}") int maxRetries,
            @Value("${notification.messaging.retry.initial-interval}") long initialInterval,
            @Value("${notification.messaging.retry.multiplier}") double multiplier,
            @Value("${notification.messaging.retry.max-interval}") long maxInterval
    ) {
        return RetryInterceptorBuilder.stateless()
                .maxRetries(maxRetries)
                .backOffOptions(initialInterval, multiplier, maxInterval)
                .recoverer(new RejectAndDontRequeueRecoverer())
                .build();
    }

    @Bean
    SimpleRabbitListenerContainerFactory notificationRabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter notificationMessageConverter,
            StatelessRetryOperationsInterceptor notificationListenerRetryInterceptor,
            @Value("${spring.rabbitmq.listener.simple.auto-startup:true}") boolean autoStartup
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(notificationMessageConverter);
        factory.setAcknowledgeMode(AcknowledgeMode.AUTO);
        factory.setAdviceChain(notificationListenerRetryInterceptor);
        factory.setDefaultRequeueRejected(false);
        factory.setAutoStartup(autoStartup);
        return factory;
    }
}
