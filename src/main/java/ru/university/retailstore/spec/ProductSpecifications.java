package ru.university.retailstore.spec;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ru.university.retailstore.model.Product;
import ru.university.retailstore.model.ProductStock;

public class ProductSpecifications {
    public static Specification<Product> withFilter(Long category, Long supplier, boolean lowStock) {
        return (root, query, cb) -> {
            List<Predicate> filters = new ArrayList<>();
            if (category != null) {
                filters.add(cb.equal(root.get("category").get("id"), category));
            }
            if (supplier != null) {
                filters.add(cb.equal(root.get("supplier").get("id"), supplier));
            }
            if (lowStock) {
                var subquery = query.subquery(Long.class);
                var stock = subquery.from(ProductStock.class);
                subquery.select(stock.get("id")).where(
                        cb.equal(stock.get("product"), root),
                        cb.lessThan(stock.get("quantity"), 5));
                filters.add(cb.exists(subquery));
            }
            return cb.and(filters.toArray(new Predicate[0]));
        };
    }
}
