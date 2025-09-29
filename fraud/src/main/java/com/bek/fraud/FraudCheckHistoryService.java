package com.bek.fraud;

import com.bek.amqp.RabbitMQMessageProducer;
import com.bek.clients.notification.NotificationRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public record FraudCheckHistoryService(FraudCheckHistoryRepository fraudCheckHistoryRepository,
                                       RabbitMQMessageProducer rabbitMQMessageProducer) {

    public boolean isFraudulentCustomer(final Integer customerId) {
        final var fraudCheckHistoryOptional = fraudCheckHistoryRepository.findByCustomerId(customerId);
        if (fraudCheckHistoryOptional.isEmpty()) {
            fraudCheckHistoryRepository.save(
                    FraudCheckHistory.builder()
                            .isFraudster(false)
                            .customerId(customerId)
                            .createdAt(LocalDateTime.now())
                            .build()
            );
            return false;
        }
        final var fraudCheckHistory = fraudCheckHistoryOptional.get();
        if (fraudCheckHistory.getIsFraudster()) {
            final var notificationRequest = new NotificationRequest(
                    fraudCheckHistory.getCustomerId(),
                    "toCustomerName",
                    String.format("Hi %s, welcome to Bek...", customerId)
            );
            rabbitMQMessageProducer.publish(notificationRequest, "internal.exchange",
                    "fraud.notification.routing-key");
        }
        return fraudCheckHistory.getIsFraudster();
    }

}
