package ru.university.retailstore.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import ru.university.retailstore.model.Role;

@Schema(description = "Создание пользователя")
public record UserRequest(
@Schema(description = "Уникальный логин", example = "cashier3") @NotBlank @Size(min = 3, max = 50) String username,
@Schema(description = "Пароль, от 8 до 72 символов", example = "Cashier12345!", accessMode = Schema.AccessMode.WRITE_ONLY)
@NotBlank @Size(min = 8, max = 72) String password,
@Schema(description = "Фамилия, имя и отчество", example = "Иванов Иван Иванович") @NotBlank @Size(max = 150) String fullName,
@Schema(description = "Роль пользователя", example = "CASHIER") @NotNull Role role
) {}
