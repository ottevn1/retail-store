package ru.university.retailstore.report;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.university.retailstore.dto.CsvImportResult;
import ru.university.retailstore.dto.CsvImportRowError;
import ru.university.retailstore.exception.ApiException;

@Service
@RequiredArgsConstructor
public class ProductImportService {
    private static final List<String> HEADER = List.of("title", "categoryId", "supplierId", "price", "storeId", "quantity");
    private final ProductRowImporter importer;

    public CsvImportResult importCsv(MultipartFile file) {
        if (file.isEmpty()) throw bad("CSV-файл пуст");
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(file.getBytes())).toString();
        } catch (IOException e) {
            throw bad("Не удалось прочитать файл. Требуется кодировка UTF-8");
        }
        if (text.startsWith("\uFEFF")) text = text.substring(1);
        String[] lines = text.split("\\R", -1);
        try {
            if (!splitLine(lines[0]).equals(HEADER)) throw new IllegalArgumentException();
        } catch (IllegalArgumentException ex) {
            throw bad("Неверный заголовок CSV. Ожидалось: " + String.join(",", HEADER));
        }

        int total = 0, imported = 0;
        List<CsvImportRowError> errors = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
            if (lines[i].isBlank()) continue;
            total++;
            try {
                importer.importRow(splitLine(lines[i]));
                imported++;
            } catch (ApiException | IllegalArgumentException ex) {
                errors.add(new CsvImportRowError(i + 1, ex.getMessage()));
            } catch (DataIntegrityViolationException ex) {
                errors.add(new CsvImportRowError(i + 1, "Нарушение ограничений базы данных"));
            }
        }
        return new CsvImportResult(total, imported, total - imported, errors);
    }

    // One product per physical row; supports commas inside double-quoted titles and escaped double quotes.
    private List<String> splitLine(String line) {
        List<String> cells = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        boolean quoted = false, closed = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (quoted) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cell.append('"'); i++;
                    } else { quoted = false; closed = true; }
                } else cell.append(ch);
            } else if (ch == ',') {
                cells.add(cell.toString().strip());
                cell.setLength(0); closed = false;
            } else if (ch == '"' && cell.toString().isBlank() && !closed) {
                cell.setLength(0); quoted = true;
            } else if (ch == '"' || (closed && !Character.isWhitespace(ch))) {
                throw new IllegalArgumentException("Неверное оформление кавычек");
            } else if (!closed) cell.append(ch);
        }
        if (quoted) throw new IllegalArgumentException("Не закрыты кавычки");
        cells.add(cell.toString().strip());
        return cells;
    }

    private ApiException bad(String message) { return new ApiException(HttpStatus.BAD_REQUEST, message); }
}
