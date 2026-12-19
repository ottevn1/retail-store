package ru.university.retailstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import ru.university.retailstore.model.Product;

@Schema(description = "Строка ABC-анализа")
public record AbcAnalysisDTO(
    @Schema(description = "Товар")
    Product product,
    @Schema(description = "Выручка в рублях")
    BigDecimal totalRevenue,
    @Schema(description = "Класс ABC: A, B или C")
    String abcClass
) {
}
