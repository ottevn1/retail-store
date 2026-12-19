package ru.university.retailstore.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.university.retailstore.dto.AbcAnalysisDTO;
import ru.university.retailstore.dto.TopProductDTO;
import ru.university.retailstore.service.AnalyticsService;

@Tag(name = "Аналитика", description = "Выручка товаров и ABC-анализ")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final AnalyticsService service;

    @Operation(summary = "Получить топ-10 товаров по выручке", description = "Текущий календарный период: день, неделя с понедельника, месяц или год. Учитывается цена на момент продажи.")
    @GetMapping("/top-products")
    public List<TopProductDTO> topProducts(@Parameter(description = "Период", schema = @io.swagger.v3.oas.annotations.media.Schema(allowableValues = {"day", "week", "month", "year"}, defaultValue = "month")) @RequestParam(defaultValue = "month") String period) {
        return service.topProducts(period);
    }

    @Operation(summary = "Получить ABC-анализ товаров", description = "Классы по выручке за всю историю: пороги 80% и 95%. Товары без продаж включены с классом C.")
    @GetMapping("/abc")
    public List<AbcAnalysisDTO> abc() {
        return service.abc();
    }
}
