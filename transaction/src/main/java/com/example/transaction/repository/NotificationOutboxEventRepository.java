package com.example.transaction.repository;

import com.example.transaction.entity.NotificationOutboxEvent;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface NotificationOutboxEventRepository extends JpaRepository<NotificationOutboxEvent, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select event from NotificationOutboxEvent event
            where event.publishedAt is null
              and event.nextAttemptAt <= :now
              and (event.lockedUntil is null or event.lockedUntil <= :now)
            order by event.createdAt
            """)
    List<NotificationOutboxEvent> findAvailableForClaim(
            @Param("now") LocalDateTime now,
            Pageable pageable
    );
}
