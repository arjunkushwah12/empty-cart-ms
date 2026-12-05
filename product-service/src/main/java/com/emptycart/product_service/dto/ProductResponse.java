package com.emptycart.product_service.dto;

import com.emptycart.product_service.domain.Product;
import com.emptycart.product_service.domain.ProductStatus;

import java.time.Instant;
import java.util.List;

public record ProductResponse(
        Long id,
        String name,
        String description,
        String brand,
        Long categoryId,
        String categoryName,
        String globalSku,
        String imageUrl,
        ProductStatus status,
        String rejectionReason,
        Long createdByUserId,
        Instant createdAt,
        List<ListingResponse> listings) {

    public static ProductResponse of(Product p, List<ListingResponse> listings) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(), p.getBrand(),
        p.getCategory().getId(), p.getCategory().getName(), p.getGlobalSku(),
                p.getImageUrl(),p.getStatus(),p.getRejectionReason(),
                p.getCreatedByUserId(),p.getCreatedAt(), listings);
    }
}
