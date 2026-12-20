package com.emptycart.order_service.dto;

import com.emptycart.order_service.domain.Order;
import com.emptycart.order_service.domain.OrderItem;
import com.emptycart.order_service.domain.OrderStatus;
import com.emptycart.order_service.domain.ShippingAddress;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class OrderDtos {

    private OrderDtos() {}

    public record ShippingAddressInput(
            @NotBlank @Size(max = 100) String fullName,
            @NotBlank @Pattern(regexp = "^[6-9]\\d{9}$",message = "Phone must be a valid 10 digit Indian mobile number") String phone,
            @NotBlank @Size(max = 200) String line1,
            @Size(max = 200) String line2,
            @Size(max = 150) String landmark,
            @NotBlank @Size(max = 100) String city,
            @NotBlank @Size(max = 100) String state,
            @NotBlank @Pattern(regexp = "^\\d{6}$", message = "Postal code must be a valid 6-digit Indian pincode") String postalCode,
            @Size(max = 60) String country,
            @Pattern(regexp = "^(HOME|WORK|OTHER)$", message = "Label must be HOME, WORK, or OTHER") String label
    ) {}

    public record PlaceOrderRequest(
            Long addressId,
            @Valid ShippingAddressInput shippingAddress,
            @Size(max = 300) String deliveryNote
            ){}

    public record ShippingAddressResponse(
            Long sourceAddressId,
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
            String deliveryNote
    ) {
        static ShippingAddressResponse of(ShippingAddress a) {
            if (a == null) return null;
            return new ShippingAddressResponse(
                    a.getSourceAddressId(),
                    a.getFullName(),
                    a.getPhone(),
                    a.getLine1(),
                    a.getLine2(),
                    a.getLandmark(),
                    a.getCity(),
                    a.getState(),
                    a.getPostalCode(),
                    a.getCountry(),
                    a.getLabel(),
                    a.getDeliveryNote()
            );
        }
    }

    public record ItemResponse(Long listingId, Long productId, String productName, String shopName,
                               BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {
        static ItemResponse of(OrderItem i) {
            return new ItemResponse(i.getListingId(), i.getProductId(), i.getProductName(), i.getShopName(),
                    i.getUnitPrice(), i.getQuantity(), i.getLineTotal());
        }
    }

    public record OrderResponse(Long id, OrderStatus status, BigDecimal total, String failureReason,
                                ShippingAddressResponse shippingAddress,
                                List<ItemResponse> items, Instant createdAt) {
        public static OrderResponse of(Order o) {
            return new OrderResponse(
                    o.getId(),
                    o.getStatus(),
                    o.getTotal(),
                    o.getFailureReason(),
                    ShippingAddressResponse.of(o.getShippingAddress()),
                    o.getItems().stream().map(ItemResponse::of).toList(),
                    o.getCreatedAt()
            );
        }
    }
}