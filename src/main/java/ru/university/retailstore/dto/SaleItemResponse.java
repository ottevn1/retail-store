package ru.university.retailstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import ru.university.retailstore.model.Product;

@Schema(description = "Товар в сохранённой продаже")
public record SaleItemResponse(
    @Schema(description = "Уникальный номер записи")
    Long id,
    @Schema(description = "Товар")
    Product product,
    @Schema(description = "Количество единиц")
    int quantity,
    @Schema(description = "Цена на момент продажи")
    int priceAtSaleTime
) {
}
