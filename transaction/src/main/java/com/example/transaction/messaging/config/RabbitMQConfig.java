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
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String FRAUD_EXCHANGE = "fraud.exchange";
    public static final String ACCOUNT_EXCHANGE = "account.exchange";

    public static final String FRAUD_ANALYSIS_COMPLETED_QUEUE = "fraud.analysis.completed.queue";
    public static final String ACCOUNT_DEBIT_COMPLETED_QUEUE = "account.debit.completed.queue";
    public static final String ACCOUNT_DEBIT_FAILED_QUEUE = "account.debit.failed.queue";
    public static final String ACCOUNT_CREDIT_COMPLETED_QUEUE = "account.credit.completed.queue";
    public static final String ACCOUNT_CREDIT_FAILED_QUEUE = "account.credit.failed.queue";
    public static final String ACCOUNT_DEBIT_REVERSED_QUEUE = "account.debit.reversed.queue";
    public static final String ACCOUNT_DEBIT_REVERSAL_FAILED_QUEUE = "account.debit.reversal.failed.queue";

    public static final String FRAUD_ANALYSIS_COMPLETED_ROUTING_KEY = "fraud.analysis.completed";
    public static final String ACCOUNT_DEBIT_COMPLETED_ROUTING_KEY = "account.debit.completed";
    public static final String ACCOUNT_DEBIT_FAILED_ROUTING_KEY = "account.debit.failed";
    public static final String ACCOUNT_CREDIT_COMPLETED_ROUTING_KEY = "account.credit.completed";
    public static final String ACCOUNT_CREDIT_FAILED_ROUTING_KEY = "account.credit.failed";
    public static final String ACCOUNT_DEBIT_REVERSED_ROUTING_KEY = "account.debit.reversed";
    public static final String ACCOUNT_DEBIT_REVERSAL_FAILED_ROUTING_KEY = "account.debit.reversal.failed";

    private static final String FRAUD_ANALYSIS_COMPLETED_DLQ = "fraud.analysis.completed.dlq";
    private static final String ACCOUNT_DEBIT_COMPLETED_DLQ = "account.debit.completed.dlq";
    private static final String ACCOUNT_DEBIT_FAILED_DLQ = "account.debit.failed.dlq";
    private static final String ACCOUNT_CREDIT_COMPLETED_DLQ = "account.credit.completed.dlq";
    private static final String ACCOUNT_CREDIT_FAILED_DLQ = "account.credit.failed.dlq";
    private static final String ACCOUNT_DEBIT_REVERSED_DLQ = "account.debit.reversed.dlq";
    private static final String ACCOUNT_DEBIT_REVERSAL_FAILED_DLQ = "account.debit.reversal.failed.dlq";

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
        return new DirectExchange(FRAUD_EXCHANGE);
    }

    @Bean
    DirectExchange accountExchange() {
        return new DirectExchange(ACCOUNT_EXCHANGE);
    }

    @Bean
    Queue fraudAnalysisCompletedQueue() {
        return QueueBuilder.durable(FRAUD_ANALYSIS_COMPLETED_QUEUE)
                .deadLetterExchange(FRAUD_EXCHANGE)
                .deadLetterRoutingKey(FRAUD_ANALYSIS_COMPLETED_DLQ)
                .build();
    }

    @Bean
    Queue accountDebitCompletedQueue() {
        return accountQueue(ACCOUNT_DEBIT_COMPLETED_QUEUE, ACCOUNT_DEBIT_COMPLETED_DLQ);
    }

    @Bean
    Queue accountDebitFailedQueue() {
        return accountQueue(ACCOUNT_DEBIT_FAILED_QUEUE, ACCOUNT_DEBIT_FAILED_DLQ);
    }

    @Bean
    Queue accountCreditCompletedQueue() {
        return accountQueue(ACCOUNT_CREDIT_COMPLETED_QUEUE, ACCOUNT_CREDIT_COMPLETED_DLQ);
    }

    @Bean
    Queue accountCreditFailedQueue() {
        return accountQueue(ACCOUNT_CREDIT_FAILED_QUEUE, ACCOUNT_CREDIT_FAILED_DLQ);
    }

    @Bean
    Queue accountDebitReversedQueue() {
        return accountQueue(ACCOUNT_DEBIT_REVERSED_QUEUE, ACCOUNT_DEBIT_REVERSED_DLQ);
    }

    @Bean
    Queue accountDebitReversalFailedQueue() {
        return accountQueue(ACCOUNT_DEBIT_REVERSAL_FAILED_QUEUE, ACCOUNT_DEBIT_REVERSAL_FAILED_DLQ);
    }

    @Bean
    Queue fraudAnalysisCompletedDeadLetterQueue() {
        return QueueBuilder.durable(FRAUD_ANALYSIS_COMPLETED_DLQ).build();
    }

    @Bean
    Queue accountDebitCompletedDeadLetterQueue() {
        return QueueBuilder.durable(ACCOUNT_DEBIT_COMPLETED_DLQ).build();
    }

    @Bean
    Queue accountDebitFailedDeadLetterQueue() {
        return QueueBuilder.durable(ACCOUNT_DEBIT_FAILED_DLQ).build();
    }

    @Bean
    Queue accountCreditCompletedDeadLetterQueue() {
        return QueueBuilder.durable(ACCOUNT_CREDIT_COMPLETED_DLQ).build();
    }

    @Bean
    Queue accountCreditFailedDeadLetterQueue() {
        return QueueBuilder.durable(ACCOUNT_CREDIT_FAILED_DLQ).build();
    }

    @Bean
    Queue accountDebitReversedDeadLetterQueue() {
        return QueueBuilder.durable(ACCOUNT_DEBIT_REVERSED_DLQ).build();
    }

    @Bean
    Queue accountDebitReversalFailedDeadLetterQueue() {
        return QueueBuilder.durable(ACCOUNT_DEBIT_REVERSAL_FAILED_DLQ).build();
    }

    @Bean
    Binding fraudAnalysisCompletedBinding(
            @Qualifier("fraudAnalysisCompletedQueue") Queue queue,
            @Qualifier("fraudExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(FRAUD_ANALYSIS_COMPLETED_ROUTING_KEY);
    }

    @Bean
    Binding accountDebitCompletedBinding(
            @Qualifier("accountDebitCompletedQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(ACCOUNT_DEBIT_COMPLETED_ROUTING_KEY);
    }

    @Bean
    Binding accountDebitFailedBinding(
            @Qualifier("accountDebitFailedQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(ACCOUNT_DEBIT_FAILED_ROUTING_KEY);
    }

    @Bean
    Binding accountCreditCompletedBinding(
            @Qualifier("accountCreditCompletedQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(ACCOUNT_CREDIT_COMPLETED_ROUTING_KEY);
    }

    @Bean
    Binding accountCreditFailedBinding(
            @Qualifier("accountCreditFailedQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(ACCOUNT_CREDIT_FAILED_ROUTING_KEY);
    }

    @Bean
    Binding accountDebitReversedBinding(
            @Qualifier("accountDebitReversedQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(ACCOUNT_DEBIT_REVERSED_ROUTING_KEY);
    }

    @Bean
    Binding accountDebitReversalFailedBinding(
            @Qualifier("accountDebitReversalFailedQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(ACCOUNT_DEBIT_REVERSAL_FAILED_ROUTING_KEY);
    }

    @Bean
    Binding fraudAnalysisCompletedDeadLetterBinding(
            @Qualifier("fraudAnalysisCompletedDeadLetterQueue") Queue queue,
            @Qualifier("fraudExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(FRAUD_ANALYSIS_COMPLETED_DLQ);
    }

    @Bean
    Binding accountDebitCompletedDeadLetterBinding(
            @Qualifier("accountDebitCompletedDeadLetterQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(ACCOUNT_DEBIT_COMPLETED_DLQ);
    }

    @Bean
    Binding accountDebitFailedDeadLetterBinding(
            @Qualifier("accountDebitFailedDeadLetterQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(ACCOUNT_DEBIT_FAILED_DLQ);
    }

    @Bean
    Binding accountCreditCompletedDeadLetterBinding(
            @Qualifier("accountCreditCompletedDeadLetterQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(ACCOUNT_CREDIT_COMPLETED_DLQ);
    }

    @Bean
    Binding accountCreditFailedDeadLetterBinding(
            @Qualifier("accountCreditFailedDeadLetterQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(ACCOUNT_CREDIT_FAILED_DLQ);
    }

    @Bean
    Binding accountDebitReversedDeadLetterBinding(
            @Qualifier("accountDebitReversedDeadLetterQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(ACCOUNT_DEBIT_REVERSED_DLQ);
    }

    @Bean
    Binding accountDebitReversalFailedDeadLetterBinding(
            @Qualifier("accountDebitReversalFailedDeadLetterQueue") Queue queue,
            @Qualifier("accountExchange") DirectExchange exchange
    ) {
        return BindingBuilder.bind(queue).to(exchange).with(ACCOUNT_DEBIT_REVERSAL_FAILED_DLQ);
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
        return QueueBuilder.durable(queueName)
                .deadLetterExchange(ACCOUNT_EXCHANGE)
                .deadLetterRoutingKey(deadLetterRoutingKey)
                .build();
    }
}
