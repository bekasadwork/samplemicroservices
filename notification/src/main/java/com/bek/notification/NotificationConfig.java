package com.bek.notification;

import lombok.Getter;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Getter
@Configuration
public class NotificationConfig {

    @Value("${rabbitmq.exchanges.internal}")
    private String internalExchange;

    @Value("${rabbitmq.queues.fraud-notification}")
    private String fraudNotificationQueue;

    @Value("${rabbitmq.queues.customer-notification}")
    private String customerNotificationQueue;

    @Value("${rabbitmq.routing-keys.fraud-notification}")
    private String fraudNotificationRoutingKey;

    @Value("${rabbitmq.routing-keys.customer-notification}")
    private String customerNotificationRoutingKey;

    @Bean
    public TopicExchange internalTopicExchange() {
        return new TopicExchange(this.internalExchange);
    }

    @Bean
    public Queue fraudNotificationQueue() {
        return new Queue(this.fraudNotificationQueue);
    }

    @Bean
    public Binding fraudNotificationBinding() {
        return BindingBuilder
                .bind(fraudNotificationQueue())
                .to(internalTopicExchange())
                .with(this.fraudNotificationRoutingKey);
    }

    @Bean
    public Queue customerNotificationQueue() {
        return new Queue(this.customerNotificationQueue);
    }

    @Bean
    public Binding customerNotificationBinding() {
        return BindingBuilder
                .bind(customerNotificationQueue())
                .to(internalTopicExchange())
                .with(this.customerNotificationRoutingKey);
    }

}