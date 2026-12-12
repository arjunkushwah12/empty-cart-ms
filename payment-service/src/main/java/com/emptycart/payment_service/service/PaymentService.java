package com.emptycart.payment_service.service;

import com.emptycart.payment_service.domain.Payment;
import com.emptycart.payment_service.domain.PaymentStatus;
import com.emptycart.payment_service.dto.ChargeRequest;
import com.emptycart.payment_service.dto.PaymentResponse;
import com.emptycart.payment_service.repository.PaymentRepository;
import com.emptycart.platform.commons.exception.ConflictException;
import com.emptycart.platform.commons.exception.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PaymentService {

    private final PaymentRepository payments;
    private final MockPaymentGateway gateway;
    public PaymentService(PaymentRepository payments,
                          @Value("${payment.mock.failure-rate:0.0}") double failureRate,
                          @Value("${payment.mock.max-amount:1000000}") BigDecimal maxAmount) {
        this.payments = payments;
        this.gateway = new  MockPaymentGateway(failureRate,maxAmount);
    }

    //idempotent

    public PaymentResponse charge(Long userId, ChargeRequest req){
        var existing = payments.findByOrderId(req.orderId());
        if(existing.isPresent()){
            return PaymentResponse.of(existing.get());
        }

        Payment payment = new Payment(req.orderId(),userId, req.amount());
        String decline = gateway.declineReason(req.amount(), ThreadLocalRandom.current().nextDouble());
        if(decline == null){
            payment.markSuccess(UUID.randomUUID().toString());
        }
        else{
            payment.markFailed(decline);
        }
        try {
            return PaymentResponse.of(payments.save(payment));
        }
        catch(DataIntegrityViolationException e)
        {
            throw new ConflictException("payment already exists for order "+req.orderId());
        }
    }

    //
    public PaymentResponse refund(Long orderId){
        Payment payment = find(orderId);
        if(payment.getStatus() == PaymentStatus.SUCCESS){
            payment.markRefunded();
            payments.save(payment);
        }
        return PaymentResponse.of(payment);
    }

    public PaymentResponse get(Long orderId){
        return PaymentResponse.of(find(orderId));
    }

    private Payment find(Long orderId){
        return payments.findByOrderId(orderId)
                .orElseThrow(()->new NotFoundException("No payment for order "+ orderId));
    }
}
