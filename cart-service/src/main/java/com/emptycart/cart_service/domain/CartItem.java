package com.emptycart.cart_service.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "vendor_product_id", nullable = false)
    private Long vendorProductId;   // the listing id in product-service; no price stored

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected CartItem() {}   // required by JPA

    public CartItem(Long userId, Long vendorProductId, int quantity) {
        this.userId = userId;
        this.vendorProductId = vendorProductId;
        this.quantity = quantity;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getVendorProductId() { return vendorProductId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

}
