package ru.university.retailstore.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import ru.university.retailstore.security.*;
import ru.university.retailstore.service.AuthService;

@Configuration @EnableMethodSecurity
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean org.springframework.security.core.userdetails.UserDetailsService userDetailsService(
            ru.university.retailstore.repository.UserRepository users) {
        return username -> {
            var user = users.findByUsernameIgnoreCase(username).orElseThrow(() ->
                    new org.springframework.security.core.userdetails.UsernameNotFoundException("Пользователь не найден"));
            return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                    .password(user.getPasswordHash() == null ? "" : user.getPasswordHash())
                    .roles(user.getRole().name()).build();
        };
    }
    @Bean SecurityFilterChain security(HttpSecurity http, AuthService auth, SecurityErrorWriter errors) throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable).formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/", "/error", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**",
                                "/api/auth/login", "/api/auth/refresh").permitAll().anyRequest().authenticated())
                .exceptionHandling(e -> e.authenticationEntryPoint((req, res, ex) -> errors.write(res, 401, "Требуется вход в систему"))
                        .accessDeniedHandler((req, res, ex) -> errors.write(res, 403, "Недостаточно прав для выполнения операции")))
                .addFilterBefore(new JwtAuthFilter(auth, errors), UsernamePasswordAuthenticationFilter.class).build();
    }
}
