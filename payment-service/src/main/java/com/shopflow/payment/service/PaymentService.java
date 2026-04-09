package com.shopflow.payment.service;

import com.shopflow.payment.event.OrderPlacedEvent;

public interface PaymentService {
    void processPayment(OrderPlacedEvent event);
}
