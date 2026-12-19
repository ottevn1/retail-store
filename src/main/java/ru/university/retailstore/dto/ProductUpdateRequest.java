package ru.university.retailstore.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import ru.university.retailstore.model.Role;

@Schema(description = "Полное изменение товара и его остатков")
public record ProductUpdateRequest(
@Schema(description = "Номер изменяемого товара", example = "1") @NotNull @Positive Long id,
@Schema(description = "Название товара", example = "Футболка") @NotBlank @Size(max = 255) String title,
@Schema(description = "Номер категории", example = "1") @NotNull @Positive Long categoryId,
@Schema(description = "Номер поставщика", example = "1") @NotNull @Positive Long supplierId,
@Schema(description = "Цена в рублях", example = "500") @NotNull @PositiveOrZero Integer price,
@Schema(description = "Дата последнего пополнения; null — сохранить текущую") @PastOrPresent LocalDate lastRestockedAt,
@Schema(description = "Полный список актуальных остатков по магазинам") @NotEmpty List<@NotNull @Valid StockRequest> stocks
) {}
