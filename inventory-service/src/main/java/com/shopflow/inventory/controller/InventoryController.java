package com.shopflow.inventory.controller;

import com.shopflow.inventory.dto.ProductResponse;
import com.shopflow.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Product stock management")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/{productId}")
    @Operation(summary = "Check stock for a product")
    public ResponseEntity<ProductResponse> checkStock(@PathVariable UUID productId) {
        return ResponseEntity.ok(inventoryService.getProductStock(productId));
    }
}
