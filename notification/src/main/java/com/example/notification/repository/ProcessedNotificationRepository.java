package com.example.notification.repository;

import com.example.notification.enums.NotificationEventType;
import com.example.notification.entity.ProcessedNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProcessedNotificationRepository extends JpaRepository<ProcessedNotification, UUID> {

    boolean existsByTransferIdAndEventType(UUID transferId, NotificationEventType eventType);
}
