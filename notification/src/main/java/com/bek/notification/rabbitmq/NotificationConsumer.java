package com.bek.notification.rabbitmq;

import com.bek.clients.notification.NotificationRequest;
import com.bek.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationService notificationService;

//    @RabbitListener(queues = "${rabbitmq.queues.notification}")
//    public void consumer(final NotificationRequest notificationRequest) {
//        log.info("Consumed {} from queue", notificationRequest);
//        notificationService.send(notificationRequest);
//    }

    @RabbitListener(queues = "${rabbitmq.queues.fraud-notification}")
    public void consumeFraudNotification(final NotificationRequest notificationRequest) {
        log.info("Consumed {} from fraud queue", notificationRequest);
        notificationService.send(notificationRequest);
    }

    @RabbitListener(queues = "${rabbitmq.queues.customer-notification}")
    public void consumeCustomerNotification(final NotificationRequest notificationRequest) {
        log.info("Consumed {} from customer queue", notificationRequest);
        notificationService.send(notificationRequest);
    }
}
