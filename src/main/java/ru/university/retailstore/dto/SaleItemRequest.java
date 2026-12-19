package ru.university.retailstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.*;

@Schema(description = "Товар в запросе продажи")
public record SaleItemRequest(
    @Schema(description = "Номер товара")
    @NotNull @Positive Long productId,
    @Schema(description = "Количество единиц")
    @NotNull @Positive Integer quantity
) {
}
