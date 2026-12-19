package ru.university.retailstore.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import ru.university.retailstore.model.Role;

@Schema(description = "Поставщик товара")
public record SupplierRequest(
@Schema(description = "Название поставщика", example = "Одежда оптом") @NotBlank @Size(max = 150) String name,
@Schema(description = "Телефон или электронная почта", example = "+7 900 000-00-00") @Size(max = 255) String contactInfo
) {}
