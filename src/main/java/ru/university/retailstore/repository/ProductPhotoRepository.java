package ru.university.retailstore.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.retailstore.model.ProductPhoto;

public interface ProductPhotoRepository extends JpaRepository<ProductPhoto, Long> {
    Optional<ProductPhoto> findByProductId(Long productId);
    boolean existsByProductId(Long productId);
    void deleteByProductId(Long productId);
}
