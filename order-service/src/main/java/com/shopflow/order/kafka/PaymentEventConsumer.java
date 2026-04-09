package com.shopflow.order.kafka;

import com.shopflow.order.event.PaymentResultEvent;
import com.shopflow.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

    private final OrderService orderService;

    @KafkaListener(topics = "${kafka.topics.payment-result:payment.result}",
                   groupId = "${spring.kafka.consumer.group-id:order-group}")
    public void handlePaymentResult(PaymentResultEvent event) {
        log.info("Received PaymentResultEvent for order {}: success={}",
                event.getOrderId(), event.isSuccess());

        if (event.isSuccess()) {
            orderService.completeOrder(event.getOrderId(), event.getTransactionId());
        } else {
            orderService.cancelOrder(event.getOrderId(), event.getFailureReason());
        }
    }
}
