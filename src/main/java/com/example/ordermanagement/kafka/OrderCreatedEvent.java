package com.example.ordermanagement.kafka;

public class OrderCreatedEvent {

    private Long orderId;
    private String product;
    private int quantity;
    private double price;

    public OrderCreatedEvent() {
    }

    public OrderCreatedEvent(
            Long orderId,
            String product,
            int quantity,
            double price) {

        this.orderId = orderId;
        this.product = product;
        this.quantity = quantity;
        this.price = price;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }
}