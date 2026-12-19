package ru.university.retailstore.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ru.university.retailstore.dto.*;
import ru.university.retailstore.exception.ApiException;
import ru.university.retailstore.security.AuthCookies;
import ru.university.retailstore.security.CurrentUser;
import ru.university.retailstore.service.AuthService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "API для аутентификации и управления сессиями")
public class AuthenticationController {
    private final AuthService service;
    private final AuthCookies cookies;

    @PutMapping("/change_password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Изменить пароль", description = "Проверяет текущий пароль и завершает все сессии пользователя.")
    public void changePassword(@Parameter(hidden = true) @AuthenticationPrincipal CurrentUser user,
                               @Valid @RequestBody ChangePasswordRequest request, HttpServletResponse response) {
        service.changePassword(user.id(), request);
        cookies.clear(response);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Обновление токена", description = "В браузере используется refresh_token из cookie. Внешний клиент может передать refreshToken в JSON. Старая пара токенов отзывается.")
    @SecurityRequirements
    public LoginResponse refresh(@RequestBody(required = false) RefreshRequest body,
                                 HttpServletRequest request, HttpServletResponse response) {
        String token = AuthCookies.read(request, AuthCookies.REFRESH);
        if ((token == null || token.isBlank()) && body != null) token = body.refreshToken();
        if (token == null || token.isBlank()) throw new ApiException(HttpStatus.UNAUTHORIZED, "Требуется токен обновления");
        LoginResponse session = service.refresh(new RefreshRequest(token));
        cookies.write(response, session);
        return session;
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Выход из системы", description = "Отзывает токены текущей сессии и удаляет cookie из браузера.")
    public void logout(HttpServletResponse response) {
        String token = (String) SecurityContextHolder.getContext().getAuthentication().getCredentials();
        service.logout(token);
        cookies.clear(response);
    }

    @PostMapping("/login")
    @Operation(summary = "Логин пользователя", description = "Логин и пароль. Браузер автоматически запоминает cookie, а ответ содержит токены для внешних клиентов.")
    @SecurityRequirements
    public LoginResponse login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        LoginResponse session = service.login(request);
        cookies.write(response, session);
        return session;
    }

    @GetMapping("/info")
    @Operation(summary = "Информация о пользователе", description = "Возвращает номер, логин, ФИО и роль пользователя без пароля.")
    public UserResponse info(@Parameter(hidden = true) @AuthenticationPrincipal CurrentUser user) {
        return service.info(user.id());
    }
}
