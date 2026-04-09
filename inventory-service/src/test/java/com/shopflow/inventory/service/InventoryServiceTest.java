package com.shopflow.inventory.service;

import com.shopflow.inventory.entity.Product;
import com.shopflow.inventory.event.OrderPlacedEvent;
import com.shopflow.inventory.exception.InsufficientStockException;
import com.shopflow.inventory.exception.ProductNotFoundException;
import com.shopflow.inventory.repository.ProductRepository;
import com.shopflow.inventory.service.impl.InventoryServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("InventoryService Unit Tests")
class InventoryServiceTest {

    @Mock private ProductRepository productRepository;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    @Test
    @DisplayName("Should reserve stock successfully when quantity is sufficient")
    void reserveStock_Success() {
        UUID productId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();

        Product product = Product.builder()
                .id(productId).name("Laptop").price(new BigDecimal("999.99"))
                .stockQuantity(10).build();

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        OrderPlacedEvent event = OrderPlacedEvent.builder()
                .orderId(orderId)
                .items(List.of(OrderPlacedEvent.OrderItemEvent.builder()
                        .productId(productId).quantity(3)
                        .unitPrice(new BigDecimal("999.99")).build()))
                .build();

        inventoryService.reserveStock(event);

        assertThat(product.getStockQuantity()).isEqualTo(7);
        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("Should throw InsufficientStockException when stock is too low")
    void reserveStock_InsufficientStock_Throws() {
        UUID productId = UUID.randomUUID();

        Product product = Product.builder()
                .id(productId).name("Laptop")
                .stockQuantity(1).build();

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        OrderPlacedEvent event = OrderPlacedEvent.builder()
                .orderId(UUID.randomUUID())
                .items(List.of(OrderPlacedEvent.OrderItemEvent.builder()
                        .productId(productId).quantity(5).build()))
                .build();

        assertThatThrownBy(() -> inventoryService.reserveStock(event))
                .isInstanceOf(InsufficientStockException.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when product does not exist")
    void getProductStock_NotFound_Throws() {
        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inventoryService.getProductStock(productId))
                .isInstanceOf(ProductNotFoundException.class);
    }
}
