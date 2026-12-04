package com.emptycart.product_service.dto;

import com.emptycart.product_service.domain.ProductStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductStatusRequest(@NotNull ProductStatus status,
                                   @Size(max = 500) String rejectionReason) {}