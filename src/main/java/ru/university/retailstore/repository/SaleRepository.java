package ru.university.retailstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.university.retailstore.model.Sale;

public interface SaleRepository extends JpaRepository<Sale, Long>, JpaSpecificationExecutor<Sale> {
boolean existsByStoreId(Long storeId);
boolean existsByCashierId(Long cashierId);
}
