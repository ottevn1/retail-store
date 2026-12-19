package ru.university.retailstore.security;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Instant;
import java.util.*;
import javax.crypto.SecretKey;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TokenService {
    private final SecretKey key;
    private final SecureRandom random = new SecureRandom();
    public TokenService(@Value("${app.jwt-secret}") String secret) {
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    public String access(Long userId, Instant expiresAt) {
        return Jwts.builder().setSubject(userId.toString()).setId(UUID.randomUUID().toString())
                .setIssuedAt(new Date()).setExpiration(Date.from(expiresAt)).signWith(key).compact();
    }
    public Long userId(String token) {
        try {
            String subject = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getSubject();
            return Long.valueOf(subject);
        } catch (JwtException | IllegalArgumentException e) { return null; }
    }
    public String refresh() {
        byte[] bytes = new byte[32]; random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
    public String hash(String token) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
