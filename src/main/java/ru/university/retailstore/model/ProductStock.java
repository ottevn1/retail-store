package ru.university.retailstore.model;

import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Entity
@Table(name = "product_stocks", uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "store_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Остаток товара в магазине")
public class ProductStock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Номер записи")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    @Schema(description = "Товар")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "store_id", nullable = false)
    @Schema(description = "Магазин")
    private Store store;

    @Column(nullable = false)
    @Schema(description = "Количество единиц")
    private int quantity;
}
