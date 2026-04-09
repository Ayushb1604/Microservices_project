package com.shopflow.inventory.kafka;

import com.shopflow.inventory.event.OrderPlacedEvent;
import com.shopflow.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final InventoryService inventoryService;

    @KafkaListener(topics = "${kafka.topics.order-placed:order.placed}",
                   groupId = "${spring.kafka.consumer.group-id:inventory-group}")
    public void handleOrderPlaced(OrderPlacedEvent event) {
        log.info("Received OrderPlacedEvent for order: {}", event.getOrderId());
        inventoryService.reserveStock(event);
    }
}
