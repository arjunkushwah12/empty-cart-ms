package com.emptycart.cart_service.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(List<CartItemResponse> items, BigDecimal subtotal,
                           int itemCount, boolean hasUnavailableItems) {}