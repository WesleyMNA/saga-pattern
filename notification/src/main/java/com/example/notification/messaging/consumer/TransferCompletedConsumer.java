package com.example.notification.messaging.consumer;

import com.example.notification.messaging.event.TransferCompletedEvent;
import com.example.notification.service.NotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class TransferCompletedConsumer {

    private final NotificationService notificationService;

    public TransferCompletedConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(
            queues = "${notification.messaging.transfer-completed-queue}",
            containerFactory = "notificationRabbitListenerContainerFactory"
    )
    public void consume(TransferCompletedEvent event) {
        notificationService.notifyTransferCompleted(event);
    }
}
