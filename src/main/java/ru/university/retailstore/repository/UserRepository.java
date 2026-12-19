package ru.university.retailstore.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.retailstore.model.*;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCaseAndIdNot(String username, Long id);
    long countByRole(Role role);
}
