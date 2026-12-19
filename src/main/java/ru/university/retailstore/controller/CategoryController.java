package ru.university.retailstore.controller;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.university.retailstore.dto.CategoryRequest;
import ru.university.retailstore.model.Category;
import ru.university.retailstore.service.ReferenceService;

@RestController @RequiredArgsConstructor @RequestMapping("/api/categories")
@Tag(name = "Категории", description = "Просмотр справочника и управление записями")
public class CategoryController {
    private final ReferenceService service;
    @GetMapping @Operation(summary = "Список категорий", description = "Возвращает записи справочника по возрастанию номера.")
    public List<Category> list() { return service.categories(); }
    @GetMapping("/{id}") @Operation(summary = "Получить категорию по id", description = "Возвращает одну запись справочника.")
    public Category get(@Parameter(description = "Номер записи", example = "1") @PathVariable Long id) { return service.category(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Добавить категорию", description = "Создаёт запись справочника. Доступно администратору и управляющему.")
    public Category create(@Valid @RequestBody CategoryRequest request) { return service.createCategory(request); }
    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Обновить категорию", description = "Обновляет данные записи. Доступно администратору и управляющему.")
    public Category update(@Parameter(description = "Номер записи") @PathVariable Long id,
                            @Valid @RequestBody CategoryRequest request) { return service.updateCategory(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Удалить категорию", description = "Категория, используемая товарами, не удаляется. Доступно администратору и управляющему.")
    public void delete(@Parameter(description = "Номер записи") @PathVariable Long id) { service.deleteCategory(id); }
}
