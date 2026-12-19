package ru.university.retailstore.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import ru.university.retailstore.dto.LoginResponse;

@Component
public class AuthCookies {
    public static final String ACCESS = "access_token";
    public static final String REFRESH = "refresh_token";

    @Value("${app.auth-cookie-secure:false}")
    private boolean secure;

    public void write(HttpServletResponse response, LoginResponse session) {
        add(response, ACCESS, session.accessToken(), "/api", session.expiresIn());
        add(response, REFRESH, session.refreshToken(), "/api/auth", 7 * 24 * 60 * 60);
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
    }

    public void clear(HttpServletResponse response) {
        add(response, ACCESS, "", "/api", 0);
        add(response, REFRESH, "", "/api/auth", 0);
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
    }

    private void add(HttpServletResponse response, String name, String value, String path, long age) {
        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(name, value)
                .httpOnly(true).secure(secure).sameSite("Strict").path(path).maxAge(age).build().toString());
    }

    public static String read(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (name.equals(cookie.getName())) return cookie.getValue();
            }
        }
        return null;
    }
}
