package com.emptycart.user_service.controller;

import com.emptycart.platform.commons.model.ApiResponse;
import com.emptycart.user_service.dto.AddressRequest;
import com.emptycart.user_service.dto.AddressResponse;
import com.emptycart.user_service.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users/me/addresses")
public class AddressController {
    private final AddressService service;

    public AddressController(AddressService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> create(@AuthenticationPrincipal Jwt jwt,
                                                               @Valid @RequestBody AddressRequest req) {
        AddressResponse created = service.create(Long.valueOf(jwt.getSubject()), req);
        return ResponseEntity
                .created(URI.create("/api/v1/users/me/addresses/"+created.id()))
                .body(ApiResponse.ok(created));
    }

    @GetMapping
    public ApiResponse<List<AddressResponse>> list(@AuthenticationPrincipal Jwt jwt){
        return ApiResponse.ok(service.list(Long.valueOf(jwt.getSubject())));
    }

    @GetMapping("/{id}")
    public ApiResponse<AddressResponse> get(@AuthenticationPrincipal Jwt jwt,
                                            @PathVariable Long id){
        return ApiResponse.ok(service.get(Long.valueOf(jwt.getSubject()), id));
    }

    @PutMapping("/{id}")
    public ApiResponse<AddressResponse>update(@AuthenticationPrincipal Jwt jwt,
                                              @PathVariable Long id,
                                              @Valid @RequestBody AddressRequest req){
        return ApiResponse.ok(service.update(Long.valueOf(jwt.getSubject()), id, req));
    }

    @PatchMapping("/{id}/default")
    public ApiResponse<AddressResponse> setDefault(@AuthenticationPrincipal Jwt jwt,
                                                   @PathVariable Long id){
        return ApiResponse.ok(service.setDefault(Long.valueOf(jwt.getSubject()), id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id){
        service.delete(Long.valueOf(jwt.getSubject()), id);
        return ResponseEntity.noContent().build();
    }


}
