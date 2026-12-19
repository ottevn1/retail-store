package ru.university.retailstore.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.university.retailstore.api.ProductApi;
import ru.university.retailstore.dto.*;
import ru.university.retailstore.report.ProductImportService;
import ru.university.retailstore.service.*;

@RestController
@RequiredArgsConstructor
public class ProductController implements ProductApi {
    private final ProductService service;
    private final PhotoService photos;
    private final ProductImportService importService;

    @Override public List<ProductResponse> getAll(Long category, Long supplier, boolean lowStock) {
        return service.search(category, supplier, lowStock);
    }

    @Override public ProductResponse update(ProductUpdateRequest request) {
        return service.update(request);
    }

    @Override public ProductResponse create(ProductRequest request) {
        return service.create(request);
    }

    @Override public void delete(Long id) {
        service.delete(id);
    }

    @Override public PhotoResponse uploadPhoto(Long id, MultipartFile file) {
        return photos.upload(id, file);
    }

    @Override public CsvImportResult importCsv(MultipartFile file) {
        return importService.importCsv(file);
    }

    @Override public ProductResponse get(Long id) {
        return service.get(id);
    }

    @Override public ResponseEntity<byte[]> photo(Long id) {
        var photo = photos.get(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(photo.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline").body(photo.getData());
    }
}
