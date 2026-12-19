package ru.university.retailstore.controller;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.university.retailstore.dto.SupplierRequest;
import ru.university.retailstore.model.Supplier;
import ru.university.retailstore.service.ReferenceService;

@RestController @RequiredArgsConstructor @RequestMapping("/api/suppliers")
@Tag(name = "Поставщики", description = "Просмотр справочника и управление записями")
public class SupplierController {
    private final ReferenceService service;
    @GetMapping @Operation(summary = "Список поставщиков", description = "Возвращает записи справочника по возрастанию номера.")
    public List<Supplier> list() { return service.suppliers(); }
    @GetMapping("/{id}") @Operation(summary = "Получить поставщика по id", description = "Возвращает одну запись справочника.")
    public Supplier get(@Parameter(description = "Номер записи", example = "1") @PathVariable Long id) { return service.supplier(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Добавить поставщика", description = "Создаёт запись справочника. Доступно администратору и управляющему.")
    public Supplier create(@Valid @RequestBody SupplierRequest request) { return service.createSupplier(request); }
    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Обновить поставщика", description = "Обновляет данные записи. Доступно администратору и управляющему.")
    public Supplier update(@Parameter(description = "Номер записи") @PathVariable Long id,
                            @Valid @RequestBody SupplierRequest request) { return service.updateSupplier(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Удалить поставщика", description = "Поставщик, используемый товарами, не удаляется. Доступно администратору и управляющему.")
    public void delete(@Parameter(description = "Номер записи") @PathVariable Long id) { service.deleteSupplier(id); }
}
