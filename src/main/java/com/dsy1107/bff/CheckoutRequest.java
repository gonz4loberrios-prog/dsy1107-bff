package com.dsy1107.bff;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record CheckoutRequest(
        @NotBlank String storeId,
        @NotEmpty @Valid List<Item> items) {

    public record Item(@NotBlank String sku, @Min(1) @Max(1000) int quantity) {}
}
