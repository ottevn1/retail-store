package ru.university.retailstore.model;

import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Товар")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Номер записи")
    private Long id;

    @Column(nullable = false)
    @Schema(description = "Название товара")
    private String title;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    @Schema(description = "Категория")
    private Category category;

    @ManyToOne
    @JoinColumn(name = "supplier_id", nullable = false)
    @Schema(description = "Поставщик")
    private Supplier supplier;

    @Column(nullable = false)
    @Schema(description = "Цена в рублях")
    private int price;
    @Column(nullable = false)
    @Schema(description = "Общий остаток")
    private int stockQuantity;
    @Schema(description = "Дата последнего пополнения")
    private LocalDate lastRestockedAt;
}
