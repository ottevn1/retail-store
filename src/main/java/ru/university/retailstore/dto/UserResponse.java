package ru.university.retailstore.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import ru.university.retailstore.model.Role;

@Schema(description = "Данные пользователя без пароля")
public record UserResponse(
@Schema(description = "Номер пользователя") Long id,
@Schema(description = "Логин") String username,
@Schema(description = "Фамилия, имя и отчество") String fullName,
@Schema(description = "Роль") Role role
) {}
