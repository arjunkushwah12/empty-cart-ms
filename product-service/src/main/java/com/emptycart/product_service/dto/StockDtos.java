package com.emptycart.product_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public final class StockDtos {
    private StockDtos() {
    }

    public record Line(@NotNull Long listingId,
                       @Min(1) int quantity){}

    public record  ReserveRequest(@NotNull Long orderId,
                                  @NotEmpty List<@Valid Line>  items){}
}
