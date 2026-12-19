package ru.university.retailstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import ru.university.retailstore.model.Store;

@Schema(description = "Остаток и признак малого запаса")
public record StockResponse(
    @Schema(description = "Магазин")
    Store store,
    @Schema(description = "Количество единиц")
    int quantity,
    @Schema(description = "Остаток меньше 5 единиц")
    boolean lowStock
) {
}
