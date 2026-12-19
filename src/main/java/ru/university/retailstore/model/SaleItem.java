package ru.university.retailstore.model;

import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Entity
@Table(name = "sale_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Позиция продажи")
public class SaleItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Номер записи")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "sale_id", nullable = false)
    @Schema(description = "Продажа")
    private Sale sale;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    @Schema(description = "Товар")
    private Product product;

    @Column(nullable = false)
    @Schema(description = "Количество единиц")
    private int quantity;
    @Column(nullable = false)
    @Schema(description = "Цена на момент продажи")
    private int priceAtSaleTime;
}
