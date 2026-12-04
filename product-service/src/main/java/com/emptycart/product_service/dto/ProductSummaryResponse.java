package com.emptycart.product_service.dto;

import com.emptycart.product_service.domain.Product;
import com.emptycart.product_service.domain.VendorProduct;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public record ProductSummaryResponse(
        Long id,
        String name,
        String brand,
        String categoryName,
        String globalSku,
        String imageUrl,
        BigDecimal minPrice,
        int listingCount) {

    public static ProductSummaryResponse of(Product p, List<VendorProduct> listings){
        BigDecimal min = listings.stream()
                .map(VendorProduct->VendorProduct.getPrice()
                )
                .min(Comparator.naturalOrder()).orElse(null);
        return new ProductSummaryResponse(p.getId(), p.getName(), p.getBrand(),
                p.getCategory().getName(),p.getGlobalSku(),p.getImageUrl(),min, listings.size());
    }
}
