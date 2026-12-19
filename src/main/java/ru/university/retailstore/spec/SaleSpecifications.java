package ru.university.retailstore.spec;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ru.university.retailstore.model.Sale;

public class SaleSpecifications {
    public static Specification<Sale> withFilter(Long storeId, LocalDate from, LocalDate to) {
        return (root, query, cb) -> {
            List<Predicate> filters = new ArrayList<>();
            if (storeId != null) {
                filters.add(cb.equal(root.get("store").get("id"), storeId));
            }
            if (from != null) {
                filters.add(cb.greaterThanOrEqualTo(root.get("soldAt"), from.atStartOfDay()));
            }
            if (to != null) {
                filters.add(cb.lessThan(root.get("soldAt"), to.plusDays(1).atStartOfDay()));
            }
            return cb.and(filters.toArray(new Predicate[0]));
        };
    }
}
