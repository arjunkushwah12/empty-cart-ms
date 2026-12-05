package com.emptycart.product_service.controller;

import com.emptycart.platform.commons.model.ApiResponse;
import com.emptycart.product_service.dto.CategoryRequest;
import com.emptycart.product_service.dto.CategoryResponse;
import com.emptycart.product_service.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<List<CategoryResponse>> tree(){
        return ApiResponse.ok(service.tree());
    }

    @GetMapping("/id")
    public ApiResponse<CategoryResponse> get(@PathVariable Long id){
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> create(@Valid @RequestBody CategoryRequest req){
        CategoryResponse created = service.create(req);
        return ResponseEntity.created(URI.create("/api/v1/categories/" + created.id()))
                .body(ApiResponse.ok(created));
    }

    @PutMapping("/{id}")
    public ApiResponse<CategoryResponse> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest req){
        return ApiResponse.ok(service.update(id,req));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id){
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
