package ru.university.retailstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;
import ru.university.retailstore.model.Category;
import ru.university.retailstore.model.Supplier;

@Schema(description = "Карточка товара")
public record ProductResponse(
    @Schema(description = "Уникальный номер записи")
    Long id,
    @Schema(description = "Название товара")
    String title,
    @Schema(description = "Категория товара")
    Category category,
    @Schema(description = "Поставщик товара")
    Supplier supplier,
    @Schema(description = "Цена в рублях")
    int price,
    @Schema(description = "Общий остаток по всем магазинам")
    int stockQuantity,
    @Schema(description = "Дата последнего пополнения")
    LocalDate lastRestockedAt,
    @Schema(description = "Остатки по магазинам")
    List<StockResponse> stocks,
    @Schema(description = "Адрес фотографии товара")
    String photoUrl
) {
}
