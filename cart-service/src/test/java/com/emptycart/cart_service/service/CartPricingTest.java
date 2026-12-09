package com.emptycart.cart_service.service;

import com.emptycart.cart_service.domain.CartItem;
import com.emptycart.cart_service.dto.CartResponse;
import com.emptycart.cart_service.dto.ListingInfo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CartPricingTest {

    private static ListingInfo listing(long id, String price, int stock, boolean purchasable) {
        return new ListingInfo(id, 1L, "Phone", null, "Shop", new BigDecimal(price), stock, purchasable);
    }

    @Test
    void availableItemsAreSummed() {
        List<CartItem> cart = List.of(new CartItem(7L, 1L, 2), new CartItem(7L, 2L, 1));
        Map<Long, ListingInfo> listings = Map.of(1L, listing(1, "100.00", 10, true), 2L, listing(2, "50.50", 5, true));

        CartResponse result = CartPricing.build(cart, listings);

        assertEquals(0, new BigDecimal("250.50").compareTo(result.subtotal()));
        assertEquals(3, result.itemCount());
        assertFalse(result.hasUnavailableItems());
    }

    @Test
    void outOfStockItemIsFlaggedAndExcludedFromTotal() {
        List<CartItem> cart = List.of(new CartItem(7L, 1L, 2));
        CartResponse result = CartPricing.build(cart, Map.of(1L, listing(1, "100.00", 0, false)));

        assertEquals("Out of stock", result.items().get(0).issue());
        assertFalse(result.items().get(0).available());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.subtotal()));
        assertTrue(result.hasUnavailableItems());
    }

    @Test
    void quantityAboveStockIsFlagged() {
        List<CartItem> cart = List.of(new CartItem(7L, 1L, 5));
        CartResponse result = CartPricing.build(cart, Map.of(1L, listing(1, "10.00", 2, true)));

        assertEquals("Only 2 left", result.items().get(0).issue());
    }

    @Test
    void listingMissingFromProductServiceIsFlagged() {
        List<CartItem> cart = List.of(new CartItem(7L, 99L, 1));
        CartResponse result = CartPricing.build(cart, Map.of());

        assertEquals("No longer available", result.items().get(0).issue());
        assertTrue(result.hasUnavailableItems());
    }
}

//package com.emptycart.cart_service.service;
//
//
//import com.emptycart.cart_service.domain.CartItem;
//import com.emptycart.cart_service.dto.CartResponse;
//import com.emptycart.cart_service.dto.ListingInfo;
//import org.junit.jupiter.api.Test;
//import static org.junit.jupiter.api.Assertions.*;
//
//import java.math.BigDecimal;
//import java.util.List;
//import java.util.Map;
//
//public class CartPricingTest {
//
//    private static ListingInfo listing(long id, String price, int stock, boolean purchasable){
//        return new ListingInfo(id,1L,"Phone",null,"Shope",new BigDecimal(price),stock, purchasable);
//    }
//
//    @Test
//    void availableItemsAreSummed(){
//        List<CartItem> cart = List.of(new CartItem(7L,1L,2),new CartItem(7L,2L,1));
//        Map<Long,ListingInfo> listings = Map.of(1L,listing(1,"100.00",10,true),2L, listing(2,"50.50",5,true));
//        CartResponse result = CartPricing.build(cart,listings);
//
//        assertEquals(0,new BigDecimal("250.50").compareTo(result.subtotal()));
//        assertEquals(3,result.itemCount());
//        assertFalse(result.hasUnavailableItems());
//    }
//
//    @Test
//    void outOfStockItemsFlaggedAndExcludedFromTotal(){
//        List<CartItem> cart = List.of(new CartItem(7L,1L,2));
//        CartResponse result = CartPricing.build(cart, Map.of(1L,listing(1,"100.00",10,false)));
//
//        assertEquals("Out of stock", result.items().get(0).issue());
//        assertFalse(result.items().get(0).available());
//        assertEquals(0,BigDecimal.ZERO.compareTo(result.subtotal()));
//        assertTrue(result.hasUnavailableItems());
//    }
//
//    @Test
//    void quantityAboveStockIsFlagged(){
//        List<CartItem> cart = List.of(new CartItem(7L,1L,5));
//        CartResponse result = CartPricing.build(cart, Map.of(1L,listing(1,"10.00",2,true)));
//
//        assertEquals("Only 2 left", result.items().get(0).issue());
//    }
//
//    @Test
//    void listingMissingFromProductServiceIsFlagged(){
//        List<CartItem> cart = List.of(new CartItem(7L,99L,1));
//        CartResponse result =CartPricing.build(cart, Map.of());
//        assertEquals("No longer available", result.items().get(0).issue());
//        assertTrue(result.hasUnavailableItems());
//    }
//}
