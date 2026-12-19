package ru.university.retailstore.controller;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.university.retailstore.dto.StoreRequest;
import ru.university.retailstore.model.Store;
import ru.university.retailstore.service.ReferenceService;

@RestController @RequiredArgsConstructor @RequestMapping("/api/stores")
@Tag(name = "Магазины", description = "Просмотр справочника и управление записями")
public class StoreController {
    private final ReferenceService service;
    @GetMapping @Operation(summary = "Список магазинов", description = "Возвращает записи справочника по возрастанию номера.")
    public List<Store> list() { return service.stores(); }
    @GetMapping("/{id}") @Operation(summary = "Получить магазин по id", description = "Возвращает одну запись справочника.")
    public Store get(@Parameter(description = "Номер записи", example = "1") @PathVariable Long id) { return service.store(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Добавить магазин", description = "Создаёт запись справочника. Доступно администратору и управляющему.")
    public Store create(@Valid @RequestBody StoreRequest request) { return service.createStore(request); }
    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Обновить магазин", description = "Обновляет данные записи. Доступно администратору и управляющему.")
    public Store update(@Parameter(description = "Номер записи") @PathVariable Long id,
                            @Valid @RequestBody StoreRequest request) { return service.updateStore(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Удалить магазин", description = "Магазин с продажами или ненулевыми остатками не удаляется. Доступно администратору и управляющему.")
    public void delete(@Parameter(description = "Номер записи") @PathVariable Long id) { service.deleteStore(id); }
}
