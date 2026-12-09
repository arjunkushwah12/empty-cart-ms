package com.emptycart.cart_service.controller;

import com.emptycart.cart_service.dto.AddCartItemRequest;
import com.emptycart.cart_service.dto.CartResponse;
import com.emptycart.cart_service.dto.UpdateCartItemRequest;
import com.emptycart.cart_service.service.CartService;
import com.emptycart.platform.commons.model.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.CacheResponse;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {
    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<CartResponse> get(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.ok(service.get(userId(jwt), jwt.getTokenValue()));
    }

    @PostMapping("/items")
    public ApiResponse<CartResponse> add(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddCartItemRequest req) {
        return ApiResponse.ok(service.add(userId(jwt), jwt.getTokenValue(), req));
    }

    @PutMapping("/items/{listingId}")
    public ApiResponse<CartResponse> update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long listingId, @Valid @RequestBody UpdateCartItemRequest req) {
        return ApiResponse.ok(service.update(userId(jwt), jwt.getTokenValue(), listingId, req));
    }

    @DeleteMapping("/items/{listingId}")
    public ResponseEntity<Void> remove(@AuthenticationPrincipal Jwt jwt, @PathVariable Long listingId) {

        service.remove(userId(jwt), listingId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(@AuthenticationPrincipal Jwt jwt) {
        service.clear(userId(jwt));
        return ResponseEntity.noContent().build();
    }

    private  static Long userId(Jwt jwt){
        return Long.valueOf(jwt.getSubject());
    }

}
