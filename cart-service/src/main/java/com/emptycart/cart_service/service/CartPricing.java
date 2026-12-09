package com.emptycart.cart_service.service;

import com.emptycart.cart_service.domain.CartItem;
import com.emptycart.cart_service.dto.CartItemResponse;
import com.emptycart.cart_service.dto.CartResponse;
import com.emptycart.cart_service.dto.ListingInfo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class CartPricing {
    private  CartPricing(){}

    public static CartResponse build(List<CartItem> items, Map<Long, ListingInfo> listings)
    {
        List<CartItemResponse> lines = new ArrayList<CartItemResponse>();
        BigDecimal subtotal = BigDecimal.ZERO;
        int count = 0;
        boolean issues = false;
        for (CartItem item : items) {
            ListingInfo l = listings.get(item.getVendorProductId());
            if (l == null) {
                lines.add(new CartItemResponse(item.getVendorProductId(),null,"Unavailable item", null, null,null, item.getQuantity(),null,false,0,"No longer available"));
                issues = true;
                continue;
            }
            String issue = null;
            if(!l.purchasable()) {
                issue = l.stock() <= 0 ? "Out of stock" : "No longer available";
            }
            else if(item.getQuantity() > l.stock()){
                issue = "Only " + l.stock() + " left";
            }
            boolean available = issue == null;
            BigDecimal lineTotal = available ? l.price().multiply(BigDecimal.valueOf(item.getQuantity())) : null;
            if(available) {
                subtotal = subtotal.add(lineTotal);
                count += item.getQuantity();
            }
            else{
                issues = true;
            }
            lines.add(new CartItemResponse(item.getVendorProductId(),l.productId(),l.productName(),l.imageUrl(),l.shopName(),l.price(), item.getQuantity(), lineTotal,available, l.stock(), issue));
        }
        return new CartResponse(lines,subtotal,count,issues);
    }
}
