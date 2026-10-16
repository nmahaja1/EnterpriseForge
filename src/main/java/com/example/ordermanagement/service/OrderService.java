package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.CreateOrderRequest;
import com.example.ordermanagement.dto.OrderResponse;
import com.example.ordermanagement.dto.UpdateOrderRequest;
import com.example.ordermanagement.kafka.OrderCreatedEvent;
import com.example.ordermanagement.kafka.OrderEventProducer;
import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.repository.OrderRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    public OrderService(
            OrderRepository orderRepository,
            OrderEventProducer orderEventProducer) {

        this.orderRepository = orderRepository;
        this.orderEventProducer = orderEventProducer;
    }

    @Cacheable("orders")
    public List<OrderResponse> getOrders() {

        System.out.println(
                "Fetching orders from PostgreSQL..."
        );

        return orderRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @CacheEvict(value = "orders", allEntries = true)
    public OrderResponse createOrder(
            CreateOrderRequest request) {

        Order order = new Order(
                null,
                request.getProduct(),
                request.getQuantity(),
                request.getPrice()
        );

        Order savedOrder =
                orderRepository.save(order);

        OrderCreatedEvent event =
                new OrderCreatedEvent(
                        savedOrder.getId(),
                        savedOrder.getProduct(),
                        savedOrder.getQuantity(),
                        savedOrder.getPrice()
                );

        orderEventProducer.publishOrderCreated(event);

        return toResponse(savedOrder);
    }

    public OrderResponse getOrderById(Long id) {

        return orderRepository.findById(id)
                .map(this::toResponse)
                .orElse(null);
    }

    @CacheEvict(value = "orders", allEntries = true)
    public OrderResponse updateOrder(
            Long id,
            UpdateOrderRequest request) {

        return orderRepository.findById(id)
                .map(existingOrder -> {

                    existingOrder.setProduct(
                            request.getProduct()
                    );

                    existingOrder.setQuantity(
                            request.getQuantity()
                    );

                    existingOrder.setPrice(
                            request.getPrice()
                    );

                    Order savedOrder =
                            orderRepository.save(existingOrder);

                    return toResponse(savedOrder);
                })
                .orElse(null);
    }

    @CacheEvict(value = "orders", allEntries = true)
    public boolean deleteOrder(Long id) {

        if (!orderRepository.existsById(id)) {
            return false;
        }

        orderRepository.deleteById(id);

        return true;
    }

    private OrderResponse toResponse(Order order) {

        return new OrderResponse(
                order.getId(),
                order.getProduct(),
                order.getQuantity(),
                order.getPrice(),
                order.getCreatedAt()
        );
    }
}