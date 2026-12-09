package com.emptycart.cart_service.service;

import com.emptycart.cart_service.client.ProductClient;
import com.emptycart.cart_service.domain.CartItem;
import com.emptycart.cart_service.dto.AddCartItemRequest;
import com.emptycart.cart_service.dto.CartResponse;
import com.emptycart.cart_service.dto.ListingInfo;
import com.emptycart.cart_service.dto.UpdateCartItemRequest;
import com.emptycart.cart_service.repository.CartItemRepository;
import com.emptycart.platform.commons.exception.BadRequestException;
import com.emptycart.platform.commons.exception.ConflictException;
import com.emptycart.platform.commons.exception.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    private static final int MAX_QUANTITY = 99;
    private final CartItemRepository items;
    private final ProductClient products;

    public  CartService(CartItemRepository items, ProductClient products) {
        this.items = items;
        this.products = products;
    }

    public CartResponse get(Long userId, String token){
        List<CartItem> cart = items.findByUserIdOrderByIdAsc(userId);
//        List<Long> ids = cart.stream()
//                .map(item -> item.getVendorProductId())
////                .map(CartItem::getVendorProductId)
//                .toList();
        List<Long> ids = new ArrayList<>();
        for (CartItem item : cart) {
            ids.add(item.getVendorProductId());
        }
        return CartPricing.build(cart, products.lookup(ids, token));
    }

    public CartResponse add(Long userId, String token, AddCartItemRequest req){
        ListingInfo listing = requireListing(req.listingId(),token);
        CartItem item = items.findByUserIdAndVendorProductId(userId,req.listingId()).orElse(null);
        int newQuantity = (item==null ? 0 : item.getQuantity())+ req.quantity();
        checkQuantity(newQuantity, listing);
        if(item==null){
            item = new CartItem(userId, req.listingId(),newQuantity);
        }
        else{
            item.setQuantity(newQuantity);
        }
        items.save(item);
        return get(userId,token);
    }

    public CartResponse update(Long userId, String token, Long listingId, UpdateCartItemRequest req) {
        CartItem item = items.findByUserIdAndVendorProductId(userId,listingId)
                .orElseThrow(()-> new NotFoundException("Item not in cart: "+listingId));
        checkQuantity(req.quantity(), requireListing(listingId,token));
        item.setQuantity(req.quantity());
        items.save(item);
        return get(userId,token);
    }

    public void remove(Long userId, Long listingId) {
        if (items.deleteByUserIdAndVendorProductId(userId, listingId) == 0) {
            throw new NotFoundException("Item not in cart: " + listingId);
        }
    }

    public void clear(Long userId){
        items.deleteByUserId(userId);
    }

    private ListingInfo requireListing(Long listingId, String token){
        ListingInfo listing = products.lookup(List.of(listingId),token).get(listingId);
        if(listing==null){
            throw new NotFoundException("listing not found: "+listingId);
        }
        if(!listing.purchasable())
        {
            throw new ConflictException("item is not available");
        }
        return listing;
    }


    private void checkQuantity(int quantity, ListingInfo listing){
        if(quantity>MAX_QUANTITY){
            throw new BadRequestException("Maximum "+MAX_QUANTITY+"per item");
        }
        if(quantity>listing.stock()){
            throw new BadRequestException("only "+ listing.stock()+" in stock");
        }
    }
}

