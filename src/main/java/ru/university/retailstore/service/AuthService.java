package ru.university.retailstore.service;

import java.time.*;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.retailstore.dto.*;
import ru.university.retailstore.exception.ApiException;
import ru.university.retailstore.model.*;
import ru.university.retailstore.repository.*;
import ru.university.retailstore.security.*;

@Service @RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final AuthSessionRepository sessions;
    private final PasswordEncoder passwords;
    private final TokenService tokens;

    @Transactional public LoginResponse login(LoginRequest request) {
        User user = users.findByUsernameIgnoreCase(request.username().strip()).orElse(null);
        if (user == null || user.getPasswordHash() == null || request.password().getBytes(StandardCharsets.UTF_8).length > 72
                || !passwords.matches(request.password(), user.getPasswordHash())) {
            throw unauthorized("Неверный логин или пароль");
        }
        AuthSession session = new AuthSession(); session.setUser(user);
        return issue(session);
    }
    @Transactional public LoginResponse refresh(RefreshRequest request) {
        AuthSession session = sessions.findLockedByRefreshHash(tokens.hash(request.refreshToken()))
                .orElseThrow(() -> unauthorized("Токен обновления недействителен"));
        if (!session.getRefreshExpiresAt().isAfter(Instant.now())) throw unauthorized("Срок действия токена обновления истёк");
        return issue(session);
    }
    @Transactional(readOnly = true) public CurrentUser authenticate(String accessToken) {
        Long id = tokens.userId(accessToken);
        if (id == null) return null;
        AuthSession session = sessions.findByAccessHash(tokens.hash(accessToken)).orElse(null);
        if (session == null || !session.getUser().getId().equals(id) || !session.getAccessExpiresAt().isAfter(Instant.now())) return null;
        User user = session.getUser();
        return new CurrentUser(user.getId(), user.getUsername(), user.getRole());
    }
    @Transactional public void logout(String accessToken) {
        sessions.findByAccessHash(tokens.hash(accessToken)).ifPresent(sessions::delete);
    }
    @Transactional(readOnly = true) public UserResponse info(Long userId) { return response(find(userId)); }
    @Transactional public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = find(userId);
        checkPassword(request.currentPassword());
        if (!passwords.matches(request.currentPassword(), user.getPasswordHash())) throw unauthorized("Текущий пароль неверен");
        checkPassword(request.newPassword());
        user.setPasswordHash(passwords.encode(request.newPassword()));
        sessions.deleteByUserId(userId);
    }
    public static void checkPassword(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Пароль должен занимать не более 72 байт UTF-8");
        }
    }
    public static UserResponse response(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getFullName(), user.getRole());
    }
    private User find(Long id) { return users.findById(id).orElseThrow(() -> unauthorized("Пользователь не найден")); }
    private LoginResponse issue(AuthSession session) {
        Instant now = Instant.now(); Instant accessExpires = now.plusSeconds(900);
        String access = tokens.access(session.getUser().getId(), accessExpires); String refresh = tokens.refresh();
        session.setAccessHash(tokens.hash(access)); session.setRefreshHash(tokens.hash(refresh));
        session.setAccessExpiresAt(accessExpires); session.setRefreshExpiresAt(now.plus(Duration.ofDays(7)));
        sessions.save(session);
        return new LoginResponse(access, refresh, "Bearer", 900, response(session.getUser()));
    }
    private ApiException unauthorized(String text) { return new ApiException(HttpStatus.UNAUTHORIZED, text); }
}
