package ru.university.retailstore.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import ru.university.retailstore.model.Role;

@Schema(description = "Магазин")
public record StoreRequest(
@Schema(description = "Адрес магазина", example = "ул. Садовая, 15") @NotBlank @Size(max = 255) String address
) {}
