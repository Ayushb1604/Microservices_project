package com.shopflow.payment.service.impl;

import com.shopflow.payment.event.OrderPlacedEvent;
import com.shopflow.payment.event.PaymentResultEvent;
import com.shopflow.payment.kafka.PaymentEventProducer;
import com.shopflow.payment.service.PaymentService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentEventProducer eventProducer;

    @Override
    @CircuitBreaker(name = "paymentGateway", fallbackMethod = "processPaymentFallback")
    public void processPayment(OrderPlacedEvent event) {
        log.info("Processing payment for order: {} amount: {}",
                event.getOrderId(), event.getTotalAmount());

        boolean paymentSuccess = callExternalGateway(event);

        PaymentResultEvent result = PaymentResultEvent.builder()
                .orderId(event.getOrderId())
                .success(paymentSuccess)
                .transactionId(paymentSuccess ? "TXN-" + UUID.randomUUID() : null)
                .failureReason(paymentSuccess ? null : "Payment declined by gateway")
                .build();

        eventProducer.publishPaymentResult(result);
    }

    public void processPaymentFallback(OrderPlacedEvent event, Throwable t) {
        log.warn("Payment fallback triggered for order {}: {}", event.getOrderId(), t.getMessage());

        PaymentResultEvent failureResult = PaymentResultEvent.builder()
                .orderId(event.getOrderId())
                .success(false)
                .failureReason("Payment service temporarily unavailable")
                .build();

        eventProducer.publishPaymentResult(failureResult);
    }

    private boolean callExternalGateway(OrderPlacedEvent event) {
        // Replace with actual Stripe/Razorpay SDK call in production
        // Simulating ~90% success rate
        return Math.random() > 0.1;
    }
}
