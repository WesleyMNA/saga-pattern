package com.example.notification.service;

import com.example.notification.entity.ProcessedNotification;
import com.example.notification.enums.NotificationEventType;
import com.example.notification.messaging.event.TransferCompletedEvent;
import com.example.notification.messaging.event.TransferFailedEvent;
import com.example.notification.repository.ProcessedNotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final ProcessedNotificationRepository processedNotificationRepository;

    @Transactional
    public void notifyTransferCompleted(TransferCompletedEvent event) {
        if (processedNotificationRepository.existsByTransferIdAndEventType(
                event.transferId(),
                NotificationEventType.TRANSFER_COMPLETED
        )) {
            logSkip(event.transferId(), NotificationEventType.TRANSFER_COMPLETED);
            return;
        }

        processedNotificationRepository.saveAndFlush(new ProcessedNotification(
                event.transferId(),
                event.correlationId(),
                NotificationEventType.TRANSFER_COMPLETED,
                event.sourceAccountNumber(),
                event.destinationAccountNumber(),
                event.amount(),
                null,
                event.occurredAt(),
                LocalDateTime.now()
        ));

        log.info(
                """
                        +--------------------------------------------------+
                        |          TRANSFERENCIA CONCLUIDA                 |
                        +--------------------------------------------------+
                        | Transferencia : {}
                        | Correlacao    : {}
                        | Origem        : {}
                        | Destino       : {}
                        | Valor         : {}
                        | Data          : {}
                        +--------------------------------------------------+""",
                event.transferId(),
                event.correlationId(),
                event.sourceAccountNumber(),
                event.destinationAccountNumber(),
                event.amount(),
                event.occurredAt()
        );
    }

    private void logSkip(UUID transferId, NotificationEventType type) {
        log.info(
                """
                        +--------------------------------------------------+
                        | [JA PROCESSADA]                                  |
                        | Transferencia : {}
                        | Resultado     : {}
                        +--------------------------------------------------+""",
                transferId,
                type
        );
    }

    @Transactional
    public void notifyTransferFailed(TransferFailedEvent event) {
        if (processedNotificationRepository.existsByTransferIdAndEventType(
                event.transferId(),
                NotificationEventType.TRANSFER_FAILED
        )) {
            logSkip(event.transferId(), NotificationEventType.TRANSFER_FAILED);
            return;
        }

        processedNotificationRepository.saveAndFlush(new ProcessedNotification(
                event.transferId(),
                event.correlationId(),
                NotificationEventType.TRANSFER_FAILED,
                event.sourceAccountNumber(),
                event.destinationAccountNumber(),
                event.amount(),
                event.failureReason(),
                event.occurredAt(),
                LocalDateTime.now()
        ));

        log.info(
                """
                        +--------------------------------------------------+
                        |             TRANSFERENCIA FALHOU                 |
                        +--------------------------------------------------+
                        | Transferencia : {}
                        | Correlacao    : {}
                        | Origem        : {}
                        | Destino       : {}
                        | Valor         : {}
                        | Motivo        : {}
                        | Data          : {}
                        +--------------------------------------------------+""",
                event.transferId(),
                event.correlationId(),
                event.sourceAccountNumber(),
                event.destinationAccountNumber(),
                event.amount(),
                event.failureReason(),
                event.occurredAt()
        );
    }
}
