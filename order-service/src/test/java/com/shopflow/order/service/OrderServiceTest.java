package com.shopflow.order.service;

import com.shopflow.order.client.InventoryClient;
import com.shopflow.order.dto.CreateOrderRequest;
import com.shopflow.order.dto.OrderItemRequest;
import com.shopflow.order.entity.Order;
import com.shopflow.order.exception.InsufficientStockException;
import com.shopflow.order.kafka.OrderEventProducer;
import com.shopflow.order.repository.OrderRepository;
import com.shopflow.order.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private OrderEventProducer eventProducer;
    @Mock private InventoryClient inventoryClient;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    @DisplayName("Should throw InsufficientStockException when product is out of stock")
    void createOrder_OutOfStock_Throws() {
        UUID productId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        OrderItemRequest itemReq = new OrderItemRequest();
        itemReq.setProductId(productId);
        itemReq.setQuantity(5);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setShippingAddress("123 Main St");
        request.setItems(List.of(itemReq));

        when(inventoryClient.checkStock(productId)).thenReturn(
            InventoryClient.ProductStockResponse.builder()
                .productId(productId)
                .inStock(false)
                .availableQuantity(0)
                .build()
        );

        assertThatThrownBy(() -> orderService.createOrder(customerId, request))
                .isInstanceOf(InsufficientStockException.class);

        verify(orderRepository, never()).save(any());
        verify(eventProducer, never()).publishOrderPlaced(any());
    }

    @Test
    @DisplayName("Should create order and publish event when stock is available")
    void createOrder_Success() {
        UUID productId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        OrderItemRequest itemReq = new OrderItemRequest();
        itemReq.setProductId(productId);
        itemReq.setQuantity(2);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setShippingAddress("456 Oak Ave");
        request.setItems(List.of(itemReq));

        when(inventoryClient.checkStock(productId)).thenReturn(
            InventoryClient.ProductStockResponse.builder()
                .productId(productId)
                .productName("Test Product")
                .inStock(true)
                .availableQuantity(10)
                .price(new BigDecimal("29.99"))
                .build()
        );

        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(UUID.randomUUID());
            return o;
        });

        doNothing().when(eventProducer).publishOrderPlaced(any());

        var response = orderService.createOrder(customerId, request);

        assertThat(response).isNotNull();
        assertThat(response.getTotalAmount()).isEqualByComparingTo("59.98");
        verify(orderRepository).save(any(Order.class));
        verify(eventProducer).publishOrderPlaced(any());
    }
}
