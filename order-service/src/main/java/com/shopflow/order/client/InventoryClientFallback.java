package com.shopflow.order.client;

import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class InventoryClientFallback implements InventoryClient {

    @Override
    public ProductStockResponse checkStock(UUID productId) {
        return ProductStockResponse.builder()
                .productId(productId)
                .inStock(false)
                .availableQuantity(0)
                .build();
    }
}
