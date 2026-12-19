package ru.university.retailstore.controller;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.university.retailstore.dto.*;
import ru.university.retailstore.service.UserService;

@RestController @RequiredArgsConstructor @RequestMapping("/api/users")
@Tag(name = "Кассиры и пользователи", description = "Управление учётными записями. Доступно администратору.")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {
    private final UserService service;
    @GetMapping @Operation(summary = "Список пользователей", description = "Список кассиров, управляющих и администраторов без паролей.")
    public List<UserResponse> list() { return service.list(); }
    @GetMapping("/{id}") @Operation(summary = "Получить пользователя по id", description = "Карточка пользователя без пароля.")
    public UserResponse get(@Parameter(description = "Номер пользователя", example = "1") @PathVariable Long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать пользователя", description = "Создаёт учётную запись с выбранной ролью. Пароль хранится в виде BCrypt-хеша.")
    public UserResponse create(@Valid @RequestBody UserRequest request) { return service.create(request); }
    @PutMapping("/{id}") @Operation(summary = "Обновить пользователя", description = "Меняет логин, ФИО и роль; пароль можно не передавать. Изменение доступа завершает существующие сессии.")
    public UserResponse update(@Parameter(description = "Номер пользователя") @PathVariable Long id,
                               @Valid @RequestBody UserUpdateRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить пользователя", description = "Удаляет пользователя без продаж. Нельзя удалить себя или последнего администратора.")
    public void delete(@Parameter(description = "Номер пользователя") @PathVariable Long id) { service.delete(id); }
}
