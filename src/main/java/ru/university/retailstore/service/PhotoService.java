package ru.university.retailstore.service;

import java.io.*;
import javax.imageio.ImageIO;
import javax.imageio.stream.ImageInputStream;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.university.retailstore.dto.PhotoResponse;
import ru.university.retailstore.exception.ApiException;
import ru.university.retailstore.model.ProductPhoto;
import ru.university.retailstore.repository.*;

@Service @RequiredArgsConstructor
public class PhotoService {
    private final ProductRepository products;
    private final ProductPhotoRepository photos;
    @Transactional public PhotoResponse upload(Long id, MultipartFile file) {
        var product = products.findLockedById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Товар не найден"));
        if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024) invalid("Фото должно иметь размер от 1 байта до 5 МБ");
        try {
            byte[] data = file.getBytes(); String mime;
            try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(data))) {
                var readers = ImageIO.getImageReaders(input);
                if (!readers.hasNext()) throw new ApiException(HttpStatus.BAD_REQUEST, "Нужна корректная фотография JPEG или PNG");
                var reader = readers.next();
                try {
                    reader.setInput(input);
                    String format = reader.getFormatName();
                    if (!format.equalsIgnoreCase("jpeg") && !format.equalsIgnoreCase("png")) invalid("Поддерживаются только JPEG и PNG");
                    int w = reader.getWidth(0), h = reader.getHeight(0);
                    if (w <= 0 || h <= 0 || (long) w * h > 10_000_000) invalid("Размер изображения не должен превышать 10 миллионов пикселей");
                    if (reader.read(0) == null) invalid("Не удалось прочитать фотографию");
                    mime = format.equalsIgnoreCase("png") ? "image/png" : "image/jpeg";
                } finally { reader.dispose(); }
            }
            ProductPhoto photo = photos.findByProductId(id).orElseGet(ProductPhoto::new);
            photo.setProduct(product); photo.setContentType(mime); photo.setData(data); photos.save(photo);
            return new PhotoResponse(id, "/api/products/" + id + "/photo", mime, data.length);
        } catch (IOException e) { throw new ApiException(HttpStatus.BAD_REQUEST, "Не удалось прочитать фотографию"); }
    }
    @Transactional(readOnly = true) public ProductPhoto get(Long id) {
        return photos.findByProductId(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Фотография товара не найдена"));
    }
    private void invalid(String text) { throw new ApiException(HttpStatus.BAD_REQUEST, text); }
}
