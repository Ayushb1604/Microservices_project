package com.shopflow.inventory.service;

import com.shopflow.inventory.dto.ProductResponse;
import com.shopflow.inventory.event.OrderPlacedEvent;
import java.util.UUID;

public interface InventoryService {
    ProductResponse getProductStock(UUID productId);
    void reserveStock(OrderPlacedEvent event);
}
