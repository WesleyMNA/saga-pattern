package com.example.transaction.messaging.producer;

import com.example.transaction.entity.NotificationOutboxEvent;
import com.example.transaction.repository.NotificationOutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationOutboxService {

    private final NotificationOutboxEventRepository repository;

    @Value("${transaction.messaging.notification-outbox-claim-lease-ms:60000}")
    private long claimLeaseMs;

    @Value("${transaction.messaging.notification-outbox-initial-retry-ms:1000}")
    private long initialRetryMs;

    @Value("${transaction.messaging.notification-outbox-max-retry-ms:60000}")
    private long maxRetryMs;

    @Transactional
    public Optional<ClaimedNotificationEvent> claimNext() {
        LocalDateTime now = LocalDateTime.now();
        return repository.findAvailableForClaim(now, PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .map(event -> {
                    event.setAttempts(event.getAttempts() + 1);
                    event.setLockedUntil(now.plusNanos(claimLeaseMs * 1_000_000));
                    repository.saveAndFlush(event);
                    return new ClaimedNotificationEvent(
                            event.getId(),
                            event.getTransferId(),
                            event.getCorrelationId(),
                            event.getEventType(),
                            event.getSourceAccountNumber(),
                            event.getDestinationAccountNumber(),
                            event.getAmount(),
                            event.getFailureReason(),
                            event.getOccurredAt(),
                            event.getAttempts()
                    );
                });
    }

    @Transactional
    public void markPublished(UUID eventId) {
        NotificationOutboxEvent event = findEvent(eventId);
        event.setPublishedAt(LocalDateTime.now());
        event.setLockedUntil(null);
        event.setLastError(null);
        repository.saveAndFlush(event);
    }

    @Transactional
    public void recordFailure(UUID eventId, RuntimeException failure) {
        NotificationOutboxEvent event = findEvent(eventId);
        String error = failure.getClass().getSimpleName() + ": " + failure.getMessage();
        event.setLastError(error.length() > 2000 ? error.substring(0, 2000) : error);
        event.setLockedUntil(null);
        event.setNextAttemptAt(LocalDateTime.now().plusNanos(retryDelayNanos(event.getAttempts())));
        repository.saveAndFlush(event);
    }

    private NotificationOutboxEvent findEvent(UUID eventId) {
        return repository.findById(eventId)
                .orElseThrow(() -> new IllegalStateException("Notification outbox event not found: " + eventId));
    }

    private long retryDelayNanos(int attempts) {
        long delayMs = Math.max(initialRetryMs, 1);
        for (int attempt = 1; attempt < attempts && delayMs < maxRetryMs; attempt++) {
            delayMs = Math.min(delayMs * 2, maxRetryMs);
        }
        return Math.min(delayMs, maxRetryMs) * 1_000_000;
    }
}
