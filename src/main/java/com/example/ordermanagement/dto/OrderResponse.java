package com.example.ordermanagement.dto;

import java.time.LocalDateTime;

public class OrderResponse {

    private Long id;
    private String product;
    private int quantity;
    private double price;
    private LocalDateTime createdAt;

    public OrderResponse(
            Long id,
            String product,
            int quantity,
            double price,
            LocalDateTime createdAt) {

        this.id = id;
        this.product = product;
        this.quantity = quantity;
        this.price = price;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}