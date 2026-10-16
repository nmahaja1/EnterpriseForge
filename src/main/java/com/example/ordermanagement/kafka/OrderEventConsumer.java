package com.example.ordermanagement.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderEventConsumer {

    @KafkaListener(
            topics = "order-created",
            groupId = "order-management-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(OrderCreatedEvent event) {

        System.out.println(
                "Kafka Event Received: "
                        + event.getOrderId()
                        + " - "
                        + event.getProduct()
        );
    }
}