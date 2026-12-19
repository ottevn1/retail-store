package ru.university.retailstore.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import ru.university.retailstore.model.Role;

@Schema(description = "Категория товара")
public record CategoryRequest(
@Schema(description = "Название категории", example = "Обувь") @NotBlank @Size(max = 150) String name
) {}
