package ru.university.retailstore.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import ru.university.retailstore.model.Role;

@Schema(description = "Загруженное фото товара")
public record PhotoResponse(
@Schema(description = "Номер товара") Long productId,
@Schema(description = "Адрес получения фотографии") String photoUrl,
@Schema(description = "Формат фотографии") String contentType,
@Schema(description = "Размер в байтах") int size
) {}
