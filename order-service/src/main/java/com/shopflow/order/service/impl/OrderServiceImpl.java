package com.shopflow.order.service.impl;

import com.shopflow.order.client.InventoryClient;
import com.shopflow.order.dto.CreateOrderRequest;
import com.shopflow.order.dto.OrderResponse;
import com.shopflow.order.entity.Order;
import com.shopflow.order.entity.OrderItem;
import com.shopflow.order.event.OrderPlacedEvent;
import com.shopflow.order.exception.InsufficientStockException;
import com.shopflow.order.exception.OrderNotFoundException;
import com.shopflow.order.kafka.OrderEventProducer;
import com.shopflow.order.repository.OrderRepository;
import com.shopflow.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer eventProducer;
    private final InventoryClient inventoryClient;

    @Override
    @Transactional
    public OrderResponse createOrder(UUID customerId, CreateOrderRequest request) {
        log.info("Creating order for customer: {}", customerId);

        Order order = Order.builder()
                .customerId(customerId)
                .status(Order.OrderStatus.PENDING)
                .shippingAddress(request.getShippingAddress())
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (var itemReq : request.getItems()) {
            var stock = inventoryClient.checkStock(itemReq.getProductId());

            if (!stock.isInStock() || stock.getAvailableQuantity() < itemReq.getQuantity()) {
                throw new InsufficientStockException(
                    "Insufficient stock for product: " + itemReq.getProductId());
            }

            BigDecimal itemTotal = stock.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            total = total.add(itemTotal);

            order.addItem(OrderItem.builder()
                    .productId(itemReq.getProductId())
                    .productName(stock.getProductName())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(stock.getPrice())
                    .build());
        }

        order.setTotalAmount(total);
        Order saved = orderRepository.save(order);
        eventProducer.publishOrderPlaced(buildOrderPlacedEvent(saved));
        log.info("Order {} created, Saga initiated", saved.getId());
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public void completeOrder(UUID orderId, String transactionId) {
        Order order = findOrderOrThrow(orderId);
        order.setStatus(Order.OrderStatus.COMPLETED);
        orderRepository.save(order);
        log.info("Order {} completed with transaction {}", orderId, transactionId);
    }

    @Override
    @Transactional
    public void cancelOrder(UUID orderId, String reason) {
        Order order = findOrderOrThrow(orderId);
        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setFailureReason(reason);
        orderRepository.save(order);
        log.warn("Order {} cancelled: {}", orderId, reason);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getCustomerOrders(UUID customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream().map(this::mapToResponse).toList();
    }

    private Order findOrderOrThrow(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
    }

    private OrderPlacedEvent buildOrderPlacedEvent(Order order) {
        List<OrderPlacedEvent.OrderItemEvent> itemEvents = order.getItems().stream()
                .map(i -> OrderPlacedEvent.OrderItemEvent.builder()
                        .productId(i.getProductId()).quantity(i.getQuantity()).unitPrice(i.getUnitPrice()).build())
                .toList();
        return OrderPlacedEvent.builder()
                .orderId(order.getId()).customerId(order.getCustomerId())
                .totalAmount(order.getTotalAmount()).items(itemEvents)
                .occurredAt(LocalDateTime.now()).build();
    }

    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId()).customerId(order.getCustomerId())
                .status(order.getStatus().name()).totalAmount(order.getTotalAmount())
                .shippingAddress(order.getShippingAddress()).createdAt(order.getCreatedAt())
                .build();
    }
}
