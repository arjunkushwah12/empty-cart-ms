package com.emptycart.order_service.domain;

public enum SagaStep {
    STARTED, RESERVING_STOCK, CHARGING_PAYMENT, CONFIRMING_STOCK, COMPLETED
}
