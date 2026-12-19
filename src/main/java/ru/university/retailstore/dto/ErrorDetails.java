package ru.university.retailstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Ответ с ошибкой")
public record ErrorDetails(
    @Schema(description = "Время ошибки")
    LocalDateTime timestamp,
    @Schema(description = "Код HTTP")
    int status,
    @Schema(description = "Сообщение об ошибке")
    String message
) {
}
