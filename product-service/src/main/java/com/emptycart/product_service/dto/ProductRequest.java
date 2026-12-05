package com.emptycart.product_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductRequest(
        @NotBlank @Size(max = 200) String name,
        @Size(max=2000) String description,
        @Size(max=100) String brand,
        @NotNull Long categoryId,
        @NotBlank @Size(max = 64) String globalSku,
        @Size(max = 500) String imageUrl
        ) {
}
