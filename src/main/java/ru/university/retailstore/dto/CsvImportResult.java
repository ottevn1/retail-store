package ru.university.retailstore.dto;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Результат построчного импорта каталога")
public record CsvImportResult(int total, int imported, int failed, List<CsvImportRowError> errors) {}
