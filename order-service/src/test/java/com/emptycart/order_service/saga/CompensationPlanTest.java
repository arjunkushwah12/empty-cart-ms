package com.emptycart.order_service.saga;

import com.emptycart.order_service.domain.SagaStep;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CompensationPlanTest {

    @Test
    void nothingToUndoBeforeAnyRemoteCall() {
        assertEquals(List.of(), CompensationPlan.forStep(SagaStep.STARTED));
    }

    @Test
    void failureWhileReservingReleasesStock() {
        assertEquals(List.of(CompensationAction.RELEASE_STOCK), CompensationPlan.forStep(SagaStep.RESERVING_STOCK));
    }

    @Test
    void failureAfterChargeRefundsThenReleases() {
        List<CompensationAction> expected = List.of(CompensationAction.REFUND_PAYMENT, CompensationAction.RELEASE_STOCK);
        assertEquals(expected, CompensationPlan.forStep(SagaStep.CHARGING_PAYMENT));
        assertEquals(expected, CompensationPlan.forStep(SagaStep.CONFIRMING_STOCK));
    }

    @Test
    void completedSagaNeedsNoCompensation() {
        assertEquals(List.of(), CompensationPlan.forStep(SagaStep.COMPLETED));
    }
}