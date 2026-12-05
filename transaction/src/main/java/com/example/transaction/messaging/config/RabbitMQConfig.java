package com.example.transaction.messaging.config;

import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.config.StatelessRetryOperationsInterceptor;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(TransactionMessagingProperties.class)
public class RabbitMQConfig {

    private final TransactionMessagingProperties properties;

    public RabbitMQConfig(TransactionMessagingProperties properties) {
        this.properties = properties;
    }

    @Bean
    @ConditionalOnMissingBean(AmqpAdmin.class)
    AmqpAdmin transactionAmqpAdmin(ConnectionFactory connectionFactory) {
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.setAutoStartup(true);
        return rabbitAdmin;
    }

    @Bean
    ApplicationRunner declareRabbitResources(RabbitAdmin rabbitAdmin) {
        return _ -> rabbitAdmin.initialize();
    }

    @Bean
    DirectExchange fraudExchange() {
        return new DirectExchange(properties.getFraudExchange());
    }

    @Bean
    DirectExchange accountExchange() {
        return new DirectExchange(properties.getAccountExchange());
    }

    @Bean
    Queue fraudAnalysisCompletedQueue() {
        return queue(
                properties.getFraudAnalysisCompletedQueue(),
                properties.getFraudExchange(),
                properties.getFraudAnalysisCompletedDlq()
        );
    }

    @Bean
    Queue accountDebitCompletedQueue() {
        return accountQueue(properties.getAccountDebitCompletedQueue(), properties.getAccountDebitCompletedDlq());
    }

    @Bean
    Queue accountDebitFailedQueue() {
        return accountQueue(properties.getAccountDebitFailedQueue(), properties.getAccountDebitFailedDlq());
    }

    @Bean
    Queue accountCreditCompletedQueue() {
        return accountQueue(properties.getAccountCreditCompletedQueue(), properties.getAccountCreditCompletedDlq());
    }

    @Bean
    Queue accountCreditFailedQueue() {
        return accountQueue(properties.getAccountCreditFailedQueue(), properties.getAccountCreditFailedDlq());
    }

    @Bean
    Queue accountDebitReversedQueue() {
        return accountQueue(properties.getAccountDebitReversedQueue(), properties.getAccountDebitReversedDlq());
    }

    @Bean
    Queue accountDebitReversalFailedQueue() {
        return accountQueue(
                properties.getAccountDebitReversalFailedQueue(),
                properties.getAccountDebitReversalFailedDlq()
        );
    }

    @Bean
    Queue fraudAnalysisCompletedDeadLetterQueue() {
        return QueueBuilder.durable(properties.getFraudAnalysisCompletedDlq()).build();
    }

    @Bean
    Queue accountDebitCompletedDeadLetterQueue() {
        return QueueBuilder.durable(properties.getAccountDebitCompletedDlq()).build();
    }

    @Bean
    Queue accountDebitFailedDeadLetterQueue() {
        return QueueBuilder.durable(properties.getAccountDebitFailedDlq()).build();
    }

    @Bean
    Queue accountCreditCompletedDeadLetterQueue() {
        return QueueBuilder.durable(properties.getAccountCreditCompletedDlq()).build();
    }

    @Bean
    Queue accountCreditFailedDeadLetterQueue() {
        return QueueBuilder.durable(properties.getAccountCreditFailedDlq()).build();
    }

    @Bean
    Queue accountDebitReversedDeadLetterQueue() {
        return QueueBuilder.durable(properties.getAccountDebitReversedDlq()).build();
    }

    @Bean
    Queue accountDebitReversalFailedDeadLetterQueue() {
        return QueueBuilder.durable(properties.getAccountDebitReversalFailedDlq()).build();
    }

    @Bean
    Binding fraudAnalysisCompletedBinding(
            @Qualifier("fraudAnalysisCompletedQueue") Queue queue,
            @Qualifier("fraudExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getFraudAnalysisCompletedRoutingKey());
    }

    @Bean
    Binding accountDebitCompletedBinding(
            @Qualifier("accountDebitCompletedQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getAccountDebitCompletedRoutingKey());
    }

    @Bean
    Binding accountDebitFailedBinding(
            @Qualifier("accountDebitFailedQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getAccountDebitFailedRoutingKey());
    }

    @Bean
    Binding accountCreditCompletedBinding(
            @Qualifier("accountCreditCompletedQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getAccountCreditCompletedRoutingKey());
    }

    @Bean
    Binding accountCreditFailedBinding(
            @Qualifier("accountCreditFailedQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getAccountCreditFailedRoutingKey());
    }

    @Bean
    Binding accountDebitReversedBinding(
            @Qualifier("accountDebitReversedQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getAccountDebitReversedRoutingKey());
    }

    @Bean
    Binding accountDebitReversalFailedBinding(
            @Qualifier("accountDebitReversalFailedQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getAccountDebitReversalFailedRoutingKey());
    }

    @Bean
    Binding fraudAnalysisCompletedDeadLetterBinding(
            @Qualifier("fraudAnalysisCompletedDeadLetterQueue") Queue queue,
            @Qualifier("fraudExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getFraudAnalysisCompletedDlq());
    }

    @Bean
    Binding accountDebitCompletedDeadLetterBinding(
            @Qualifier("accountDebitCompletedDeadLetterQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getAccountDebitCompletedDlq());
    }

    @Bean
    Binding accountDebitFailedDeadLetterBinding(
            @Qualifier("accountDebitFailedDeadLetterQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getAccountDebitFailedDlq());
    }

    @Bean
    Binding accountCreditCompletedDeadLetterBinding(
            @Qualifier("accountCreditCompletedDeadLetterQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getAccountCreditCompletedDlq());
    }

    @Bean
    Binding accountCreditFailedDeadLetterBinding(
            @Qualifier("accountCreditFailedDeadLetterQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getAccountCreditFailedDlq());
    }

    @Bean
    Binding accountDebitReversedDeadLetterBinding(
            @Qualifier("accountDebitReversedDeadLetterQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getAccountDebitReversedDlq());
    }

    @Bean
    Binding accountDebitReversalFailedDeadLetterBinding(
            @Qualifier("accountDebitReversalFailedDeadLetterQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(properties.getAccountDebitReversalFailedDlq());
    }

    @Bean
    MessageConverter transactionMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    StatelessRetryOperationsInterceptor transactionListenerRetryInterceptor() {
        return RetryInterceptorBuilder.stateless()
                .maxRetries(2)
                .backOffOptions(1_000, 2.0, 5_000)
                .recoverer(new RejectAndDontRequeueRecoverer())
                .build();
    }

    @Bean
    SimpleRabbitListenerContainerFactory transactionRabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter transactionMessageConverter,
            StatelessRetryOperationsInterceptor transactionListenerRetryInterceptor
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(transactionMessageConverter);
        factory.setAcknowledgeMode(AcknowledgeMode.AUTO);
        factory.setAdviceChain(transactionListenerRetryInterceptor);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }

    private Queue accountQueue(String queueName, String deadLetterRoutingKey) {
        return queue(queueName, properties.getAccountExchange(), deadLetterRoutingKey);
    }

    private Queue queue(String queueName, String deadLetterExchange, String deadLetterRoutingKey) {
        return QueueBuilder.durable(queueName)
                .deadLetterExchange(deadLetterExchange)
                .deadLetterRoutingKey(deadLetterRoutingKey)
                .build();
    }
}
