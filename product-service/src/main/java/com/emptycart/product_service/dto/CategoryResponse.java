package com.emptycart.product_service.dto;

import com.emptycart.product_service.domain.Category;

import java.util.List;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        String slug,
        Long parentId,
        String path,
        List<CategoryResponse> children
) {
    public static CategoryResponse of(Category c, List<CategoryResponse> children) {
        Long parentId = c.getParent() != null ? c.getParent().getId() : null;
        return new CategoryResponse(
                c.getId(),
                c.getName(),
                c.getDescription(),
                c.getSlug(),
                parentId,
                c.getPath(),
                children
        );
    }
}
