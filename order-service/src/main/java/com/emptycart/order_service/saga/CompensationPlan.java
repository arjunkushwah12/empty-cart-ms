package com.emptycart.order_service.saga;

import com.emptycart.order_service.domain.SagaStep;

import java.util.List;

public final class CompensationPlan {

    private CompensationPlan() {}

    public static List<CompensationAction> forStep(SagaStep reached) {
        return switch (reached) {
            case RESERVING_STOCK -> List.of(CompensationAction.RELEASE_STOCK);
            case CHARGING_PAYMENT,CONFIRMING_STOCK -> List.of(CompensationAction.REFUND_PAYMENT,CompensationAction.RELEASE_STOCK);
            default -> List.of();
        };
    }
}
