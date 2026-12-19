package ru.university.retailstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import ru.university.retailstore.model.Product;

@Schema(description = "Товар и выручка")
public record TopProductDTO(
    @Schema(description = "Товар")
    Product product,
    @Schema(description = "Выручка в рублях")
    BigDecimal totalRevenue
) {
}
