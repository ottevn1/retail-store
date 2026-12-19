package ru.university.retailstore.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Schema(description = "Кассир или пользователь системы")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Номер пользователя", example = "1")
    private Long id;

    @Column(nullable = false, unique = true)
    @Schema(description = "Логин пользователя", example = "cashier1")
    private String username;

    @JsonIgnore
    @Schema(hidden = true)
    private String passwordHash;

    @Schema(description = "Фамилия, имя и отчество")
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20) default 'CASHIER'")
    @Builder.Default
    private Role role = Role.CASHIER;
}
