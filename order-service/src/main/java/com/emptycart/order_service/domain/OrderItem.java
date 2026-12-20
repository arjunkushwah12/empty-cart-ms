package com.emptycart.order_service.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name ="order_id", nullable = false)
    private Order order;

    @Column(nullable = false)
    private Long listingId;

    private Long productId;

    @Column(length = 200)
    private String productName;

    @Column(length = 150)
    private String  shopName;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;
    @Column(nullable = false)
    private int  quantity;
    @Column(nullable = false,precision = 12, scale = 2)
    private BigDecimal lineTotal;

    protected OrderItem() {}

    public OrderItem(Long listingId, Long productId, String productName, String shopName,
                     BigDecimal unitPrice, int quantity) {
        this.listingId = listingId;
        this.productId = productId;
        this.productName = productName;
        this.shopName = shopName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    void setOrder(Order order) { this.order = order; }

    public Long getListingId() { return listingId; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getShopName() { return shopName; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public BigDecimal getLineTotal() { return lineTotal; }
}
