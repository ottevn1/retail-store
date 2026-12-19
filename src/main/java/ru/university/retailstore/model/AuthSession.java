package ru.university.retailstore.model;

import java.time.Instant;
import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "auth_sessions")
@Getter @Setter @NoArgsConstructor
public class AuthSession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(nullable = false, unique = true, length = 64)
    private String accessHash;
    @Column(nullable = false, unique = true, length = 64)
    private String refreshHash;
    @Column(nullable = false)
    private Instant accessExpiresAt;
    @Column(nullable = false)
    private Instant refreshExpiresAt;
}
