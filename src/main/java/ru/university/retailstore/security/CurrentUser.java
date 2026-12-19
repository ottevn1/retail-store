package ru.university.retailstore.security;

import java.security.Principal;
import org.springframework.security.core.context.SecurityContextHolder;
import ru.university.retailstore.model.Role;

public record CurrentUser(Long id, String username, Role role) implements Principal {
    @Override public String getName() { return username; }
    public static CurrentUser get() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof CurrentUser u ? u : null;
    }
}
