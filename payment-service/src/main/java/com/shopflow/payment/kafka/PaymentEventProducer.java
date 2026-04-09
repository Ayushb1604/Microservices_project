package com.shopflow.payment.kafka;

import com.shopflow.payment.event.PaymentResultEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.payment-result:payment.result}")
    private String paymentResultTopic;

    public void publishPaymentResult(PaymentResultEvent event) {
        log.info("Publishing PaymentResultEvent for order: {} success: {}",
                event.getOrderId(), event.isSuccess());
        kafkaTemplate.send(paymentResultTopic, event.getOrderId().toString(), event);
    }
}
