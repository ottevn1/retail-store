package ru.university.retailstore.config;

import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.university.retailstore.model.*;
import ru.university.retailstore.repository.*;

@Component
@RequiredArgsConstructor
@Profile("!test")
public class DataInitializer implements ApplicationRunner {
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final StoreRepository storeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwords;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (categoryRepository.count() == 0) {
            categoryRepository.saveAll(List.of(
                    Category.builder().name("Футболки").build(),
                    Category.builder().name("Брюки").build(),
                    Category.builder().name("Куртки").build()));
        }
        if (supplierRepository.count() == 0) {
            supplierRepository.saveAll(List.of(
                    Supplier.builder().name("Текстиль").contactInfo("textile@example.com").build(),
                    Supplier.builder().name("Одежда оптом").contactInfo("opt@example.com").build()));
        }
        if (storeRepository.count() == 0) {
            storeRepository.saveAll(List.of(
                    Store.builder().address("ул. Ленина, 10").build(),
                    Store.builder().address("ул. Мира, 25").build(),
                    Store.builder().address("ул. Центральная, 8").build()));
        }
        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                    User.builder().username("cashier1").build(),
                    User.builder().username("cashier2").build()));
        }
        for (User user : userRepository.findAll()) {
            if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
                user.setPasswordHash(passwords.encode("Cashier12345!"));
            }
            if (user.getFullName() == null) user.setFullName(user.getUsername());
            if (user.getRole() == null) user.setRole(Role.CASHIER);
        }
        if (userRepository.findByUsernameIgnoreCase("admin").isEmpty()) {
            userRepository.save(User.builder().username("admin").fullName("Администратор")
                    .role(Role.ADMIN).passwordHash(passwords.encode("Admin12345!")).build());
        }
    }
}
