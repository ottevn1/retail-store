package ru.university.retailstore.model;

import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Entity
@Table(name = "suppliers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Поставщик")
public class Supplier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Номер записи")
    private Long id;

    @Column(nullable = false)
    @Schema(description = "Название")
    private String name;
    @Schema(description = "Контактные данные поставщика")
    private String contactInfo;
}
