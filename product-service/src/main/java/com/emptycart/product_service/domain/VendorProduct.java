package com.emptycart.product_service.domain;

import com.emptycart.platform.commons.exception.ConflictException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "vendor_products", uniqueConstraints = @UniqueConstraint(columnNames = {"product_id","vendor_user_id"}))
public class VendorProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "product_id",nullable = false)
    private Product product;

    @Column(name="vendor_user_id",nullable = false)
    private Long vendorUserId;  //the token subject; no cross service key

    @Column(length = 500)
    private String shopName;

    @Column(nullable = false,precision=10,scale=2)
    private BigDecimal price;

    @Column(nullable = false)
    private int stock; //available

    @Column(nullable = false)
    private int stockReserved; //held for pending orders

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private  ConditionType conditionType;


    @Column(length = 1000)
    private String sellerNotes;

    @Column(nullable = false)
    private boolean active;

    @Version
    private Long version; /* optimistic locking against overselling */

    @Column(nullable = false,updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected VendorProduct() {}

    public VendorProduct(Product product, Long vendorUserId, String shopName, BigDecimal price,
                         int stock, ConditionType conditionType, String sellerNotes) {
        this.product = product;
        this.vendorUserId = vendorUserId;
        this.shopName = shopName;
        this.price = price;
        this.stock = stock;
        this.conditionType = conditionType;
        this.sellerNotes = sellerNotes;
    }

    @PrePersist
    void onCreate(){
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate(){
        updatedAt = Instant.now();
    }

    //saga step for : confirm, or release as the compensation
    public void reserve(int quantity){
        requirePositive(quantity);
        if(quantity > stock){
            throw new ConflictException("insufficient stock");
        }
        stock -= quantity;
        stockReserved += quantity;
    }

    public void confirm(int quantity){
        requirePositive(quantity);
        if(stockReserved < quantity){
            throw new ConflictException("stock reservation not found");
        }
        stockReserved -= quantity;
    }

    public void release(int quantity){
        requirePositive(quantity);
        if(stockReserved < quantity){
            throw new ConflictException("stock reservation not found");
        }
        stockReserved -= quantity;
        stock += quantity;
    }

    private static void requirePositive(int quantity) {
        if(quantity <= 0){
            throw new IllegalArgumentException("quantity must be positive");
        }
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public Long getVendorUserId() { return vendorUserId; }
    public String getShopName() { return shopName; }
    public void setShopName(String shopName) { this.shopName = shopName; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public int getStockReserved() { return stockReserved; }
    public ConditionType getConditionType() { return conditionType; }
    public void setConditionType(ConditionType conditionType) { this.conditionType = conditionType; }
    public String getSellerNotes() { return sellerNotes; }
    public void setSellerNotes(String sellerNotes) { this.sellerNotes = sellerNotes; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

}
