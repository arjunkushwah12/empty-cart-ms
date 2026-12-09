package com.emptycart.cart_service.dto;

import java.math.BigDecimal;

// what product-service returns for one listing (same fields as its lookup response)
public record ListingInfo(Long id, Long productId, String productName, String imageUrl,
                          String shopName, BigDecimal price, int stock, boolean purchasable) {}