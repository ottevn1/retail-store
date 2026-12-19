package ru.university.retailstore.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import ru.university.retailstore.model.Role;

@Schema(description = "Смена своего пароля")
public record ChangePasswordRequest(
@Schema(description = "Текущий пароль", accessMode = Schema.AccessMode.WRITE_ONLY) @NotBlank String currentPassword,
@Schema(description = "Новый пароль, от 8 до 72 символов", accessMode = Schema.AccessMode.WRITE_ONLY)
@NotBlank @Size(min = 8, max = 72) String newPassword
) {}
