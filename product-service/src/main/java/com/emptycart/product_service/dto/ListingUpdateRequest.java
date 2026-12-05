package com.emptycart.product_service.dto;

import com.emptycart.product_service.domain.ConditionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ListingUpdateRequest(@NotNull @DecimalMin("0.01") BigDecimal price,
                                   @Min(0) int stock,
                                   @NotNull ConditionType conditionType,
                                   @Size(max = 1000) String sellerNotes,
                                   boolean active) {}