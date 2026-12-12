package com.emptycart.payment_service.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MockPaymentGatewayTest {

    private final BigDecimal max = new BigDecimal("1000");

    @Test
    void successWhenRollIsAboveFailureRate() {
        assertNull(new MockPaymentGateway(0.2, max).declineReason(new BigDecimal("50"), 0.5));
    }

    @Test
    void declinedWhenRollIsBelowFailureRate() {
        assertEquals("Payment declined (mock)",
                new MockPaymentGateway(0.2, max).declineReason(new BigDecimal("50"), 0.1));
    }

    @Test
    void failureRateOneAlwaysDeclines() {
        assertNotNull(new MockPaymentGateway(1.0, max).declineReason(new BigDecimal("50"), 0.999));
    }

    @Test
    void amountAboveLimitIsDeclinedEvenWithZeroFailureRate() {
        assertEquals("Amount exceeds limit",
                new MockPaymentGateway(0.0, max).declineReason(new BigDecimal("1000.01"), 0.9));
    }
}