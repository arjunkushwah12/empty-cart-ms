package com.emptycart.order_service.exception;

public class SagaStepException extends RuntimeException {
    public SagaStepException(String message) {
        super(message);
    }
}
