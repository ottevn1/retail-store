package ru.university.retailstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ошибка в строке CSV")
public record CsvImportRowError(int lineNumber, String message) {}
