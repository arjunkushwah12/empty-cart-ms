package com.emptycart.cart_service.dto;

import java.math.BigDecimal;

public record CartItemResponse(Long listingId, Long productId, String productName, String imageUrl,
                               String shopName, BigDecimal unitPrice, int quantity, BigDecimal lineTotal,
                               boolean available, int stock, String issue) {}