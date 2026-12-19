package ru.university.retailstore.controller;

import java.time.LocalDate;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.university.retailstore.dto.SaleRequest;
import ru.university.retailstore.dto.SaleResponse;
import ru.university.retailstore.service.SaleService;

@Tag(name = "Продажи", description = "Регистрация продаж и история по магазинам")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sales")
public class SaleController {
    private final SaleService service;

    @Operation(summary = "Зарегистрировать продажу", description = "Транзакционно списывает товар в выбранном магазине. При нехватке любой позиции весь чек отменяется. Кассир указывает собственный номер.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse create(@Valid @RequestBody SaleRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Получить историю продаж", description = "Фильтры по магазину и датам включительно. Пагинация начинается с page=0, по умолчанию size=20; новые продажи идут первыми.")
    @GetMapping
    public Page<SaleResponse> getAll(@Parameter(description = "Номер магазина; пусто — все магазины") @RequestParam(required = false) Long storeId,
                                    @Parameter(description = "Начальная дата включительно, ГГГГ-ММ-ДД") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                    @Parameter(description = "Конечная дата включительно, ГГГГ-ММ-ДД") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                    @ParameterObject @PageableDefault(size = 20, sort = "soldAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.search(storeId, from, to, pageable);
    }
}
