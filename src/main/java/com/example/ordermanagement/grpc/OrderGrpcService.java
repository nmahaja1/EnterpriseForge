package com.example.ordermanagement.grpc;

import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.repository.OrderRepository;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
public class OrderGrpcService extends OrderServiceGrpc.OrderServiceImplBase {

    private final OrderRepository orderRepository;

    public OrderGrpcService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public void getOrder(
            GetOrderRequest request,
            StreamObserver<OrderResponse> responseObserver) {

        Long orderId = request.getOrderId();

        Order order = orderRepository.findById(orderId)
                .orElse(null);

        if (order == null) {
            responseObserver.onError(
                    io.grpc.Status.NOT_FOUND
                            .withDescription("Order not found")
                            .asRuntimeException()
            );
            return;
        }

        OrderResponse response = OrderResponse.newBuilder()
                .setId(order.getId())
                .setProduct(order.getProduct())
                .setQuantity(order.getQuantity())
                .setPrice(order.getPrice())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}