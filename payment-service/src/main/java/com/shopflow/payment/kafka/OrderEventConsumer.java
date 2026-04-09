package com.shopflow.payment.kafka;

import com.shopflow.payment.event.OrderPlacedEvent;
import com.shopflow.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final PaymentService paymentService;

    @KafkaListener(topics = "${kafka.topics.order-placed:order.placed}",
                   groupId = "${spring.kafka.consumer.group-id:payment-group}")
    public void handleOrderPlaced(OrderPlacedEvent event) {
        log.info("Received OrderPlacedEvent for payment processing: {}", event.getOrderId());
        paymentService.processPayment(event);
    }
}
