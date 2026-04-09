package com.shopflow.order.service;

import com.shopflow.order.dto.CreateOrderRequest;
import com.shopflow.order.dto.OrderResponse;
import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderResponse createOrder(UUID customerId, CreateOrderRequest request);
    void completeOrder(UUID orderId, String transactionId);
    void cancelOrder(UUID orderId, String reason);
    List<OrderResponse> getCustomerOrders(UUID customerId);
}
