package com.example.transaction.saga;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class SagaEventProcessorFactory {

    private final Map<Class<?>, SagaEventProcessor<?>> processors;

    public SagaEventProcessorFactory(List<SagaEventProcessor<?>> processors) {
        this.processors = processors.stream()
                .collect(Collectors.toUnmodifiableMap(
                        SagaEventProcessor::eventType,
                        Function.identity(),
                        (first, second) -> {
                            throw new IllegalStateException(
                                    "Multiple Saga processors registered for event type "
                                            + first.eventType().getName()
                            );
                        }
                ));
    }

    @SuppressWarnings("unchecked")
    public <T> SagaEventProcessor<T> getProcessor(Class<T> eventType) {
        SagaEventProcessor<?> processor = processors.get(eventType);
        if (processor == null) {
            throw new IllegalArgumentException("No Saga processor registered for event type " + eventType.getName());
        }
        return (SagaEventProcessor<T>) processor;
    }
}
