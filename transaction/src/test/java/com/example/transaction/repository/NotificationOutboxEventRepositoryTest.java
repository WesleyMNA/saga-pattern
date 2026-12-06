package com.example.transaction.repository;

import com.example.transaction.entity.NotificationOutboxEvent;
import com.example.transaction.messaging.event.TransferCompletedEvent;
import com.example.transaction.messaging.producer.NotificationOutboxService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(NotificationOutboxService.class)
class NotificationOutboxEventRepositoryTest {

    @Autowired
    private NotificationOutboxEventRepository repository;

    @Autowired
    private NotificationOutboxService outboxService;

    @Test
    void persistsClaimsAndMarksOutboxEventAsPublished() {
        var now = LocalDateTime.now();
        var event = new TransferCompletedEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "source",
                "destination",
                new BigDecimal("12.50"),
                now
        );
        NotificationOutboxEvent saved = repository.saveAndFlush(NotificationOutboxEvent.completed(event, now));

        var claimed = outboxService.claimNext();

        assertThat(claimed).isPresent();
        assertThat(claimed.get().id()).isEqualTo(saved.getId());
        assertThat(claimed.get().attempts()).isEqualTo(1);
        outboxService.markPublished(saved.getId());

        assertThat(outboxService.claimNext()).isEmpty();
        assertThat(repository.findById(saved.getId()).orElseThrow().getPublishedAt()).isNotNull();
    }

    @Test
    void preventsDuplicateTransferResultOutboxEvents() {
        UUID transferId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        var event = new TransferCompletedEvent(
                transferId,
                UUID.randomUUID(),
                "source",
                "destination",
                new BigDecimal("12.50"),
                now
        );
        repository.saveAndFlush(NotificationOutboxEvent.completed(event, now));

        var duplicate = new TransferCompletedEvent(
                transferId,
                UUID.randomUUID(),
                "source",
                "destination",
                new BigDecimal("12.50"),
                now
        );
        assertThatThrownBy(() -> repository.saveAndFlush(NotificationOutboxEvent.completed(duplicate, now)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void allowsDifferentFinalResultsForTheSameTransfer() {
        UUID transferId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        var completed = new TransferCompletedEvent(
                transferId, UUID.randomUUID(), "source", "destination", new BigDecimal("12.50"), now
        );
        repository.saveAndFlush(NotificationOutboxEvent.completed(completed, now));

        var failed = new com.example.transaction.messaging.event.TransferFailedEvent(
                transferId,
                UUID.randomUUID(),
                "source",
                "destination",
                new BigDecimal("12.50"),
                "failure",
                now
        );
        repository.saveAndFlush(NotificationOutboxEvent.failed(failed, now));

        assertThat(repository.count()).isEqualTo(2);
    }
}
