package ru.university.retailstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.retailstore.model.Store;

public interface StoreRepository extends JpaRepository<Store, Long> {
}
