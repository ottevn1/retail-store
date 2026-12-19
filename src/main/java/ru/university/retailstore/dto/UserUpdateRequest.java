package ru.university.retailstore.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import ru.university.retailstore.model.Role;

@Schema(description = "Изменение пользователя")
public record UserUpdateRequest(
@Schema(description = "Уникальный логин") @NotBlank @Size(min = 3, max = 50) String username,
@Schema(description = "Новый пароль; null — сохранить прежний", accessMode = Schema.AccessMode.WRITE_ONLY)
@Size(min = 8, max = 72) String password,
@Schema(description = "Фамилия, имя и отчество") @NotBlank @Size(max = 150) String fullName,
@Schema(description = "Роль пользователя") @NotNull Role role
) {}
