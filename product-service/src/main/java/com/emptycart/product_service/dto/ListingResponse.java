package com.emptycart.product_service.dto;

import com.emptycart.product_service.domain.ConditionType;
import com.emptycart.product_service.domain.VendorProduct;

import java.math.BigDecimal;

public record ListingResponse(Long id, Long productId, Long vendorUserId, String shopName,
                              BigDecimal price, int stock, ConditionType conditionType,
                              String sellerNotes, boolean active) {

    public static ListingResponse of(VendorProduct v) {
        return new ListingResponse(v.getId(), v.getProduct().getId(), v.getVendorUserId(),
                v.getShopName(), v.getPrice(), v.getStock(), v.getConditionType(),
                v.getSellerNotes(), v.isActive());
    }
}