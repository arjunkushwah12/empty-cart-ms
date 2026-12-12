package com.emptycart.payment_service.controller;

import com.emptycart.payment_service.dto.ChargeRequest;
import com.emptycart.payment_service.dto.PaymentResponse;
import com.emptycart.payment_service.service.PaymentService;
import com.emptycart.platform.commons.model.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/v1/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ApiResponse<PaymentResponse> charge(@AuthenticationPrincipal Jwt jwt,
                                               @Valid @RequestBody ChargeRequest req){
        return ApiResponse.ok(service.charge(Long.valueOf(jwt.getSubject()), req));
    }

    @PostMapping("/{orderId}/refund")
    public ApiResponse<PaymentResponse> refund(@PathVariable Long orderId){
        return ApiResponse.ok(service.refund(orderId));
    }

    @GetMapping("/{orderId}")
    public ApiResponse<PaymentResponse> get(@PathVariable Long orderId){
        return ApiResponse.ok(service.get(orderId));
    }
}
