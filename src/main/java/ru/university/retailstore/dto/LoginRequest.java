package ru.university.retailstore.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import ru.university.retailstore.model.Role;

@Schema(description = "Данные для входа")
public record LoginRequest(
@Schema(description = "Логин", example = "admin") @NotBlank String username,
@Schema(description = "Пароль", example = "Admin12345!", accessMode = Schema.AccessMode.WRITE_ONLY)
@NotBlank @Size(max = 72) String password
) {}
