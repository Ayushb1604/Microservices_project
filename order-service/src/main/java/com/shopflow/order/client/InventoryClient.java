package com.shopflow.order.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.math.BigDecimal;
import java.util.UUID;

@FeignClient(name = "inventory-service", fallback = InventoryClientFallback.class)
public interface InventoryClient {

    @GetMapping("/api/inventory/{productId}")
    ProductStockResponse checkStock(@PathVariable UUID productId);

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    class ProductStockResponse {
        private UUID productId;
        private String productName;
        private int availableQuantity;
        private BigDecimal price;
        private boolean inStock;
    }
}
