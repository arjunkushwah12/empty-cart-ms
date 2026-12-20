package com.emptycart.order_service.controller;

import com.emptycart.order_service.dto.OrderDtos.*;
import com.emptycart.order_service.service.OrderService;
import com.emptycart.platform.commons.exception.BadRequestException;
import com.emptycart.platform.commons.model.ApiResponse;
import com.emptycart.platform.commons.model.PageResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> place(
            @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody PlaceOrderRequest req) {
        log.debug("Received request to place order: {} ",jwt.getSubject().toString());
        if (idempotencyKey != null && !idempotencyKey.matches("^[A-Za-z0-9._-]{8,64}$")) {
            log.error("Invalid idempotency key {}",idempotencyKey);
            throw new BadRequestException("Idempotency-Key must be 8-64 letters, digits, dot, underscore or hyphen");
        }
        log.debug("Received request to place order: {} ",jwt.getSubject().toString());
        OrderResponse created = service.placeOrder(Long.valueOf(jwt.getSubject()), jwt.getTokenValue(), idempotencyKey, req);
        log.debug("Placed order: {} ",created);
        return ResponseEntity.created(URI.create("/api/v1/orders/" + created.id())).body(ApiResponse.ok(created));
    }

    @GetMapping
    public ApiResponse<PageResponse<OrderResponse>> mine(@AuthenticationPrincipal Jwt jwt,
                                                         @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.mine(Long.valueOf(jwt.getSubject()), page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> get(@AuthenticationPrincipal Jwt jwt,
                                          @PathVariable Long id){
        List<String> roles = jwt.getClaimAsStringList("roles");
        boolean admin = roles != null && roles.contains("ADMIN");
        return ApiResponse.ok(service.get(id,Long.valueOf(jwt.getSubject()), admin));
    }
}
