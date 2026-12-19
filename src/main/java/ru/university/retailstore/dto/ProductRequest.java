package ru.university.retailstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

@Schema(description = "Создание товара")
public record ProductRequest(
    @Schema(description = "Название товара")
    @NotBlank @Size(max = 255) String title,
    @Schema(description = "Номер категории")
    @NotNull @Positive Long categoryId,
    @Schema(description = "Номер поставщика")
    @NotNull @Positive Long supplierId,
    @Schema(description = "Цена в рублях")
    @NotNull @PositiveOrZero Integer price,
    @Schema(description = "Дата последнего пополнения")
    @PastOrPresent LocalDate lastRestockedAt,
    @Schema(description = "Остатки по магазинам")
    @NotEmpty List<@NotNull @Valid StockRequest> stocks
) {
}
