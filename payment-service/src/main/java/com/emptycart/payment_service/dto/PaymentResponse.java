package com.emptycart.payment_service.dto;

import com.emptycart.payment_service.domain.Payment;
import com.emptycart.payment_service.domain.PaymentStatus;

import java.math.BigDecimal;

public record PaymentResponse(
        Long orderId,
        PaymentStatus status,
        BigDecimal amount,
        String txnRef,
        String failureReason) {
    public static PaymentResponse of(Payment p){
        return new PaymentResponse(p.getOrderId(), p.getStatus(), p.getAmount(), p.getTxnRef(), p.getFailureReason());
    }
}
