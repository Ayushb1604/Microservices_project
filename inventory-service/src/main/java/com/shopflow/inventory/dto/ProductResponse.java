package com.shopflow.inventory.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class ProductResponse {
    private UUID productId;
    private String productName;
    private int availableQuantity;
    private BigDecimal price;
    private boolean inStock;
}
