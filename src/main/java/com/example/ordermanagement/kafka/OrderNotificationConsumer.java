package com.example.ordermanagement.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderNotificationConsumer {

    @KafkaListener(
            topics = "order-created",
            groupId = "notification-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(OrderCreatedEvent event) {

        System.out.println(
                "Sending order confirmation for order: "
                        + event.getOrderId()
        );

        System.out.println(
                "Product: " + event.getProduct()
                        + ", Quantity: " + event.getQuantity()
        );

        System.out.println(
                "Order confirmation sent!"
        );
    }
}