package ru.university.retailstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

@Schema(description = "Регистрация продажи")
public record SaleRequest(
    @Schema(description = "Номер магазина")
    @NotNull @Positive Long storeId,
    @Schema(description = "Номер кассира")
    @NotNull @Positive Long cashierId,
    @Schema(description = "Позиции продажи")
    @NotEmpty List<@NotNull @Valid SaleItemRequest> items
) {
}
