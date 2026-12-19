package ru.university.retailstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.retailstore.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
