package com.emptycart.product_service.controller;

import com.emptycart.platform.commons.model.ApiResponse;
import com.emptycart.platform.commons.model.PageResponse;
import com.emptycart.product_service.dto.ListingLookupResponse;
import com.emptycart.product_service.dto.ListingRequest;
import com.emptycart.product_service.dto.ListingResponse;
import com.emptycart.product_service.dto.ListingUpdateRequest;
import com.emptycart.product_service.service.VendorProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/vendor-products")
public class VendorProductController {
    private final VendorProductService service;

    public VendorProductController(VendorProductService service){
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ListingResponse>> create(@AuthenticationPrincipal Jwt jwt,
                                                               @Valid @RequestBody ListingRequest req){
        ListingResponse created = service.create(Long.valueOf(jwt.getSubject()), req);
        return ResponseEntity.created(URI.create("/api/v1/vendor-products" + created.id()))
                .body(ApiResponse.ok(created));
    }

    @GetMapping("/mine")
    public ApiResponse<PageResponse<ListingResponse>> mine(@AuthenticationPrincipal Jwt jwt,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.mine(Long.valueOf(jwt.getSubject()), page, size));
    }

    @PutMapping("/{id}")
    public ApiResponse<ListingResponse> update(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
            @Valid @RequestBody ListingUpdateRequest req){
        return ApiResponse.ok(service.update(id,Long.valueOf(jwt.getSubject()),req));
    }

    @GetMapping("/lookup")
    public ApiResponse<List<ListingLookupResponse>> lookup(@RequestParam List<Long> ids) {
        return ApiResponse.ok(service.lookup(ids));
    }
}
