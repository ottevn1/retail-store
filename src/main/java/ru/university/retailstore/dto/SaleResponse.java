package ru.university.retailstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;
import ru.university.retailstore.model.Store;
import ru.university.retailstore.model.User;

@Schema(description = "Сохранённая продажа")
public record SaleResponse(
    @Schema(description = "Уникальный номер записи")
    Long id,
    @Schema(description = "Магазин")
    Store store,
    @Schema(description = "Позиции продажи")
    List<SaleItemResponse> items,
    @Schema(description = "Дата и время продажи")
    LocalDateTime soldAt,
    @Schema(description = "Кассир")
    User cashier
) {
}
