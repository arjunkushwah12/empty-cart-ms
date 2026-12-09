package com.emptycart.product_service.dto;

import com.emptycart.product_service.domain.ProductStatus;
import com.emptycart.product_service.domain.VendorProduct;
import org.springframework.cache.annotation.CacheEvict;

import java.math.BigDecimal;
@CacheEvict(value = "publicProducts", allEntries = true)
public record ListingLookupResponse(Long id, Long productId, String productName, String imageUrl,
                                    String shopName, BigDecimal price, int stock, boolean purchasable) {

    public static ListingLookupResponse of(VendorProduct v) {
        boolean purchasable = v.isActive()
                && v.getProduct().getStatus() == ProductStatus.ACTIVE
                && v.getStock() > 0;
        return new ListingLookupResponse(v.getId(), v.getProduct().getId(), v.getProduct().getName(),
                v.getProduct().getImageUrl(), v.getShopName(), v.getPrice(), v.getStock(), purchasable);
    }
}