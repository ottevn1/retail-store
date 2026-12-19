package ru.university.retailstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.retailstore.model.Supplier;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
}
