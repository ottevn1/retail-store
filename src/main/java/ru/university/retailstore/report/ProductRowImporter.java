package ru.university.retailstore.report;

import java.util.List;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.university.retailstore.dto.ProductRequest;
import ru.university.retailstore.dto.StockRequest;
import ru.university.retailstore.service.ProductService;

@Component
@RequiredArgsConstructor
public class ProductRowImporter {
    private final ProductService products;
    private final Validator validator;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void importRow(List<String> cells) {
        if (cells.size() != 6) throw new IllegalArgumentException("Ожидалось 6 столбцов");
        ProductRequest product;
        try {
            product = new ProductRequest(cells.get(0), Long.valueOf(cells.get(1)),
                    Long.valueOf(cells.get(2)), Integer.valueOf(cells.get(3)), null,
                    List.of(new StockRequest(Long.valueOf(cells.get(4)), Integer.valueOf(cells.get(5)))));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Идентификаторы, цена и количество должны быть целыми числами");
        }
        var violations = validator.validate(product);
        if (!violations.isEmpty()) {
            var violation = violations.iterator().next();
            throw new IllegalArgumentException("Неверное значение поля " + violation.getPropertyPath());
        }
        products.create(product);
    }
}
