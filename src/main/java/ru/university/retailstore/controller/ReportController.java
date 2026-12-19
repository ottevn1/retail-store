package ru.university.retailstore.controller;

import java.io.IOException;
import java.time.LocalDate;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.university.retailstore.exception.ApiException;
import ru.university.retailstore.service.ReportService;

@Tag(name = "Отчёты", description = "Выгрузка выручки в Excel")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService service;

    @Operation(summary = "Выгрузить отчёт по выручке в Excel", description = "Книга xlsx с листами «Выручка» и «Тепловая карта». Можно выбрать магазин и даты. Без дат — текущий месяц по сегодня.")
    @GetMapping(value = "/revenue/export", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> export(@Parameter(description = "Формат файла", schema = @io.swagger.v3.oas.annotations.media.Schema(allowableValues = {"xlsx"})) @RequestParam(defaultValue = "xlsx") String format,
                                         @Parameter(description = "Начальная дата включительно, ГГГГ-ММ-ДД") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                         @Parameter(description = "Конечная дата включительно, ГГГГ-ММ-ДД") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                         @Parameter(description = "Номер магазина; пусто — все магазины") @RequestParam(required = false) Long storeId) throws IOException {
        if (!format.equalsIgnoreCase("xlsx")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Нужен формат xlsx");
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=revenue.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(service.revenue(from, to, storeId));
    }
}
