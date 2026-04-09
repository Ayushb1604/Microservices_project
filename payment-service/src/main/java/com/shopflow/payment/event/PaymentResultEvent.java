package com.shopflow.payment.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PaymentResultEvent {
    private UUID orderId;
    private boolean success;
    private String failureReason;
    private String transactionId;
}
