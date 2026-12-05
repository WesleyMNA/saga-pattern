package com.example.transaction.saga;

public interface SagaEventProcessor<T> {

    Class<T> eventType();

    void process(T event);
}
