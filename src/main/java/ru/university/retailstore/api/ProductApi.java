package ru.university.retailstore.api;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.university.retailstore.dto.*;

@RequestMapping("/api/products")
@Tag(name = "Каталог товаров")
public interface ProductApi {
    @GetMapping
    @Operation(summary = "Каталог с фильтрами по категории, поставщику и остатку (lowStock)", description = "Возвращает товары, подходящие под заданные фильтры. Малый остаток — меньше 5 единиц хотя бы в одном магазине.")
    List<ProductResponse> getAll(@Parameter(description = "Номер категории") @RequestParam(required = false) Long category,
                                 @Parameter(description = "Номер поставщика") @RequestParam(required = false) Long supplier,
                                 @Parameter(description = "Только товары с малым остатком") @RequestParam(defaultValue = "false") boolean lowStock);

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Изменить товар", description = "Номер в поле id тела запроса. Обновляет данные и остатки; история цен продаж сохраняется.")
    ProductResponse update(@Valid @RequestBody ProductUpdateRequest request);

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Добавить товар в каталог", description = "Создаёт товар и остатки по магазинам. Общий остаток рассчитывается автоматически.")
    ProductResponse create(@Valid @RequestBody ProductRequest request);

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Удалить товар", description = "Номер передаётся параметром id. Удаляет товар, если он не участвовал в продажах.")
    void delete(@Parameter(description = "Номер товара", example = "1") @RequestParam @Positive Long id);

    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Загрузить фото товара", description = "Принимает JPEG или PNG до 5 МБ и 10 миллионов пикселей. Новая фотография заменяет предыдущую.")
    PhotoResponse uploadPhoto(@Parameter(description = "Номер товара") @PathVariable Long id,
                              @Parameter(description = "Файл фотографии JPEG или PNG") @RequestPart("file") MultipartFile file);

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Импорт товаров из CSV", description = "UTF-8, заголовок title,categoryId,supplierId,price,storeId,quantity. Каждая строка создаёт товар и его остаток; ошибки возвращаются с номерами строк.")
    CsvImportResult importCsv(@Parameter(description = "CSV-файл") @RequestPart("file") MultipartFile file);

    @GetMapping("/{id}")
    @Operation(summary = "Карточка товара", description = "Данные товара, остатки по магазинам и адрес фотографии, если она загружена.")
    ProductResponse get(@Parameter(description = "Номер товара", example = "1") @PathVariable Long id);

    // Used by photoUrl in product cards. Kept out of the documentation list to match the lab's catalog section.
    @Hidden
    @GetMapping(value = "/{id}/photo", produces = {"image/jpeg", "image/png"})
    ResponseEntity<byte[]> photo(@PathVariable Long id);
}
