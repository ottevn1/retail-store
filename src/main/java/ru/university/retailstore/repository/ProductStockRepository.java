package ru.university.retailstore.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.retailstore.model.ProductStock;

public interface ProductStockRepository extends JpaRepository<ProductStock, Long> {
    List<ProductStock> findByProductIdOrderByStoreId(Long productId);
    Optional<ProductStock> findByProductIdAndStoreId(Long productId, Long storeId);
void deleteByProductId(Long productId);
void deleteByStoreId(Long storeId);
boolean existsByStoreIdAndQuantityGreaterThan(Long storeId, int quantity);
}
