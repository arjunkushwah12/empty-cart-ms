package com.emptycart.order_service.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "saga_state",uniqueConstraints = @UniqueConstraint(columnNames = "order_id"))
public class SagaState {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="order_id",nullable = false)
    private Long orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length=30)
    private SagaStep step = SagaStep.STARTED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length=30)
    private  SagaStatus status = SagaStatus.RUNNING;

    @Column(length=300)
    private String lastError;

    private Instant updatedAt;

    protected  SagaState() {} //for jpa

    public SagaState(Long orderId)
    {
        this.orderId = orderId;
    }

    @PrePersist
    @PreUpdate
    void touch()
    {
        updatedAt = Instant.now();
    }
    public void advanced(SagaStep next){this.step = next;}
    public void complete(){this.step = SagaStep.COMPLETED;this.status = SagaStatus.COMPLETED;}
    public void compensated(String error) { this.status = SagaStatus.COMPENSATED; this.lastError = error; }
    public void compensationFailed(String error) { this.status = SagaStatus.COMPENSATION_FAILED; this.lastError = error; }

    public Long getOrderId() { return orderId; }
    public SagaStep getStep() { return step; }
    public SagaStatus getStatus() { return status; }

}
