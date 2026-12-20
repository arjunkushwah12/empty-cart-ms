package com.emptycart.order_service.client;

import java.math.BigDecimal;
import java.util.List;

public final class RemoteDtos {

    private RemoteDtos() {}

    public record CartLine(Long listingId, Long productId, String productName, String shopName, BigDecimal unitPrice, int quantity, BigDecimal lineTotal, boolean available) {
    }
    public record CartView(List<CartLine> items,BigDecimal subtotal, int itemCount, boolean hasUnavailableItems) {
    }
    public record StockLine(Long listingId, int quantity) {
    }
    public record ReserveBody(Long orderId,List<StockLine> items){
    }
    public record ChargeBody(Long orderId,BigDecimal amount){
    }
    public record PaymentView(Long orderId, String status, BigDecimal amount, String txnRef, String failureReasons){
    }

    public record UserAddressView(
            Long id,
            String fullName,
            String phone,
            String line1,
            String line2,
            String landmark,
            String city,
            String state,
            String postalCode,
            String country,
            String label,
            boolean isDefault
    ) {}
}
