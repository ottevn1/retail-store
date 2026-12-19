package ru.university.retailstore.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.retailstore.model.SaleItem;

public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {
    List<SaleItem> findBySaleSoldAtGreaterThanEqualAndSaleSoldAtLessThan(LocalDateTime from, LocalDateTime to);
boolean existsByProductId(Long productId);
}
