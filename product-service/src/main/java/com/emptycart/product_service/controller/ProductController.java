package com.emptycart.product_service.controller;

import com.emptycart.platform.commons.model.ApiResponse;
import com.emptycart.platform.commons.model.PageResponse;
import com.emptycart.product_service.dto.ProductRequest;
import com.emptycart.product_service.dto.ProductResponse;
import com.emptycart.product_service.dto.ProductStatusRequest;
import com.emptycart.product_service.dto.ProductSummaryResponse;
import com.emptycart.product_service.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) { this.service = service; }

    @GetMapping
    public ApiResponse<PageResponse<ProductSummaryResponse>> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.search(search, categoryId, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(service.getPublic(id));
    }

    @GetMapping("/mine")
    public ApiResponse<PageResponse<ProductResponse>> mine(@AuthenticationPrincipal Jwt jwt,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.mine(Long.valueOf(jwt.getSubject()), page, size));
    }

    @GetMapping("/pending")
    public ApiResponse<PageResponse<ProductResponse>> pending(@RequestParam(defaultValue = "0") int page,
                                                              @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.pending(page, size));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(@AuthenticationPrincipal Jwt jwt,
                                                               @Valid @RequestBody ProductRequest req) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        boolean admin = roles != null && roles.contains("ADMIN");
        ProductResponse created = service.create(req, Long.valueOf(jwt.getSubject()), admin);
        return ResponseEntity.created(URI.create("/api/v1/products/" + created.id()))
                .body(ApiResponse.ok(created));
    }

    @PutMapping("/{id}")
    public ApiResponse<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody ProductRequest req) {
        return ApiResponse.ok(service.update(id, req));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<ProductResponse> setStatus(@PathVariable Long id,
                                                  @Valid @RequestBody ProductStatusRequest req) {
        return ApiResponse.ok(service.setStatus(id, req));
    }
}