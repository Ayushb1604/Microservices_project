package com.shopflow.inventory.service.impl;

import com.shopflow.inventory.dto.ProductResponse;
import com.shopflow.inventory.entity.Product;
import com.shopflow.inventory.event.OrderPlacedEvent;
import com.shopflow.inventory.exception.InsufficientStockException;
import com.shopflow.inventory.exception.ProductNotFoundException;
import com.shopflow.inventory.repository.ProductRepository;
import com.shopflow.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductStock(UUID productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + productId));

        return ProductResponse.builder()
                .productId(product.getId())
                .productName(product.getName())
                .availableQuantity(product.getStockQuantity())
                .price(product.getPrice())
                .inStock(product.getStockQuantity() > 0)
                .build();
    }

    @Override
    @Transactional
    public void reserveStock(OrderPlacedEvent event) {
        for (var item : event.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found: " + item.getProductId()));

            if (product.getStockQuantity() < item.getQuantity()) {
                throw new InsufficientStockException(
                    "Cannot reserve stock for product: " + product.getName());
            }

            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);
            log.info("Reserved {} units of '{}' for order {}",
                    item.getQuantity(), product.getName(), event.getOrderId());
        }
    }
}
