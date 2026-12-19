package ru.university.retailstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.*;

@Schema(description = "Остаток в магазине")
public record StockRequest(
    @Schema(description = "Номер магазина")
    @NotNull @Positive Long storeId,
    @Schema(description = "Количество единиц")
    @NotNull @PositiveOrZero Integer quantity
) {
}
