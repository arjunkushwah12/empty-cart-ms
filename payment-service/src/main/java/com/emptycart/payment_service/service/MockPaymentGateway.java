package com.emptycart.payment_service.service;

import java.math.BigDecimal;

public class MockPaymentGateway {

    private final double  failureRate;
    private final BigDecimal  maxAmount;

    public MockPaymentGateway(double failureRate, BigDecimal maxAmount) {
        this.failureRate = failureRate;
        this.maxAmount = maxAmount;
    }

    //Returns a decline reason,
    // or null when the charge succeeds. roll is a number in [0, 1).

    public String declineReason( BigDecimal amount, double roll ){
        if(amount.compareTo(maxAmount)>0){
            return "Amount exceeds limit";
        }
        if(roll<failureRate){
            return "Payment declined (mock)";
        }
        return null;
    }
}
