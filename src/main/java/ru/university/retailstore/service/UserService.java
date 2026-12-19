package ru.university.retailstore.service;

import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.retailstore.dto.*;
import ru.university.retailstore.exception.ApiException;
import ru.university.retailstore.model.*;
import ru.university.retailstore.repository.*;
import ru.university.retailstore.security.CurrentUser;

@Service @RequiredArgsConstructor @Transactional(readOnly = true)
public class UserService {
    private final UserRepository users;
    private final SaleRepository sales;
    private final AuthSessionRepository sessions;
    private final PasswordEncoder passwords;
    public List<UserResponse> list() { return users.findAll(Sort.by("id")).stream().map(AuthService::response).toList(); }
    public UserResponse get(Long id) { return AuthService.response(find(id)); }
    @Transactional public UserResponse create(UserRequest request) {
        String username = username(request.username(), 0L); AuthService.checkPassword(request.password());
        return AuthService.response(users.save(User.builder().username(username).fullName(request.fullName().strip())
                .role(request.role()).passwordHash(passwords.encode(request.password())).build()));
    }
    @Transactional public UserResponse update(Long id, UserUpdateRequest request) {
        User user = find(id); String name = username(request.username(), id);
        if (user.getRole() == Role.ADMIN && request.role() != Role.ADMIN) protectLastAdmin();
        boolean revoke = user.getRole() != request.role() || !user.getUsername().equals(name) || request.password() != null;
        if (request.password() != null) {
            AuthService.checkPassword(request.password()); user.setPasswordHash(passwords.encode(request.password()));
        }
        user.setUsername(name); user.setFullName(request.fullName().strip()); user.setRole(request.role());
        if (revoke) sessions.deleteByUserId(id);
        return AuthService.response(user);
    }
    @Transactional public void delete(Long id) {
        User user = find(id);
        if (CurrentUser.get() != null && CurrentUser.get().id().equals(id)) conflict("Нельзя удалить свою учётную запись");
        if (user.getRole() == Role.ADMIN) protectLastAdmin();
        if (sales.existsByCashierId(id)) conflict("Пользователь указан в истории продаж и не может быть удалён");
        sessions.deleteByUserId(id); users.delete(user);
    }
    private void protectLastAdmin() { if (users.countByRole(Role.ADMIN) <= 1) conflict("Нельзя удалить или понизить роль последнего администратора"); }
    private String username(String value, Long id) {
        String name = value.strip().toLowerCase(Locale.ROOT);
        if (name.length() < 3 || name.chars().anyMatch(Character::isWhitespace)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Логин должен содержать не менее 3 символов без пробелов");
        }
        if (users.existsByUsernameIgnoreCaseAndIdNot(name, id)) conflict("Пользователь с таким логином уже существует");
        return name;
    }
    private User find(Long id) { return users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Пользователь не найден")); }
    private void conflict(String message) { throw new ApiException(HttpStatus.CONFLICT, message); }
}
