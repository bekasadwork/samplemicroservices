package com.bek.customer;

import com.bek.amqp.RabbitMQMessageProducer;
import com.bek.clients.fraud.FraudCheckResponse;
import com.bek.clients.fraud.FraudClient;
import com.bek.clients.notification.NotificationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public record CustomerService(CustomerRepository customerRepository, FraudClient fraudClient, RabbitMQMessageProducer rabbitMQMessageProducer) {
    public void registerCustomer(final CustomerRegistrationRequest customerRegistrationRequest) {
        final var customer = Customer.builder()
                .firstName(customerRegistrationRequest.firstName())
                .lastName(customerRegistrationRequest.lastName())
                .email(customerRegistrationRequest.email())
                .build();
        // todo: check if email valid
        // todo: check if email not taken
        // todo: store customer in db
        // todo: check if fraudster
        customerRepository.saveAndFlush(customer);
//        final var fraudCheckResponse = restTemplate.getForObject("http://fraud/api/v1/fraud-checks/{customerId}",
//                FraudCheckResponse.class,
//                customer.getId());
//        log.info("fraudcheckresponse")

        FraudCheckResponse fraudCheckResponse = fraudClient.isFraudster(customer.getId());

        if (fraudCheckResponse.isFraudster()) {
            throw new IllegalStateException("fraudster");
        }

        NotificationRequest notificationRequest = new NotificationRequest(
                customer.getId(),
                customer.getEmail(),
                String.format("Hi %s, welcome to Amigoscode...",
                        customer.getFirstName())
        );
        rabbitMQMessageProducer.publish(
                notificationRequest,
                "internal.exchange",
                "customer.notification.routing-key"
        );

        // todo send notification
    }
}
