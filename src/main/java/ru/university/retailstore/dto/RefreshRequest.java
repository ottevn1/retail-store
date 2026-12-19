package ru.university.retailstore.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import ru.university.retailstore.model.Role;

@Schema(description = "Обновление сессии")
public record RefreshRequest(
@Schema(description = "Необязателен в браузере; для внешнего клиента — токен из ответа на вход") String refreshToken
) {}
