package com.example.notification.messaging.consumer;

import com.example.notification.messaging.event.TransferFailedEvent;
import com.example.notification.service.NotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class TransferFailedConsumer {

    private final NotificationService notificationService;

    public TransferFailedConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(
            queues = "${notification.messaging.transfer-failed-queue}",
            containerFactory = "notificationRabbitListenerContainerFactory"
    )
    public void consume(TransferFailedEvent event) {
        notificationService.notifyTransferFailed(event);
    }
}
