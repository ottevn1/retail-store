package ru.university.retailstore.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import ru.university.retailstore.model.Role;

@Schema(description = "Результат входа или обновления токенов")
public record LoginResponse(
@Schema(description = "JWT для внешних клиентов; браузер использует cookie автоматически") String accessToken,
@Schema(description = "Токен обновления; при обновлении выдаётся новый") String refreshToken,
@Schema(description = "Тип авторизации", example = "Bearer") String tokenType,
@Schema(description = "Срок действия access-токена в секундах", example = "900") long expiresIn,
@Schema(description = "Текущий пользователь") UserResponse user
) {}
