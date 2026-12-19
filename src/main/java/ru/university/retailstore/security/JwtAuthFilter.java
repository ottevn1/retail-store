package ru.university.retailstore.security;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Set;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.university.retailstore.service.AuthService;

@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final AuthService auth;
    private final SecurityErrorWriter errors;

    @Override protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().substring(request.getContextPath().length()).startsWith("/api/");
    }

    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // Cookies are SameSite=Strict; reject browser writes from a different origin, including other localhost ports.
        if (!Set.of("GET", "HEAD", "OPTIONS").contains(request.getMethod()) && !sameOrigin(request)) {
            errors.write(response, 403, "Запрос с другого источника запрещён");
            return;
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.equals("/api/auth/login") || path.equals("/api/auth/refresh")) {
            chain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");
        String token = header == null ? AuthCookies.read(request, AuthCookies.ACCESS)
                : header.startsWith("Bearer ") ? header.substring(7) : "";
        if (token != null) {
            CurrentUser user = auth.authenticate(token);
            if (user == null) {
                errors.write(response, 401, "Токен недействителен или срок его действия истёк");
                return;
            }
            var authentication = new UsernamePasswordAuthenticationToken(user, token,
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.role().name())));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        chain.doFilter(request, response);
    }

    private boolean sameOrigin(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        String fetchSite = request.getHeader("Sec-Fetch-Site");
        if (origin == null) return fetchSite == null || fetchSite.equals("same-origin") || fetchSite.equals("none");
        try {
            URI uri = URI.create(origin);
            int port = uri.getPort() == -1 ? ("https".equals(uri.getScheme()) ? 443 : 80) : uri.getPort();
            return request.getScheme().equalsIgnoreCase(uri.getScheme())
                    && request.getServerName().equalsIgnoreCase(uri.getHost()) && request.getServerPort() == port;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
