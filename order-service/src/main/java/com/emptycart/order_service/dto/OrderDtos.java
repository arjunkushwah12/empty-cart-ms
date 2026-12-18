package com.emptycart.order_service.dto;

import com.emptycart.order_service.domain.Order;
import com.emptycart.order_service.domain.OrderItem;
import com.emptycart.order_service.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class OrderDtos {

    private OrderDtos() {}

    public record ItemResponse(Long listingId, Long productId, String productName, String shopName,
                               BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {
        static ItemResponse of(OrderItem i) {
            return new ItemResponse(i.getListingId(), i.getProductId(), i.getProductName(), i.getShopName(),
                    i.getUnitPrice(), i.getQuantity(), i.getLineTotal());
        }
    }

    public record OrderResponse(Long id, OrderStatus status, BigDecimal total, String failureReason,
                                List<ItemResponse> items, Instant createdAt) {
        public static OrderResponse of(Order o) {
            return new OrderResponse(o.getId(), o.getStatus(), o.getTotal(), o.getFailureReason(),
                    o.getItems().stream().map(ItemResponse::of).toList(), o.getCreatedAt());
        }
    }
}