package ru.university.retailstore.model;

import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Продажа")
public class Sale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Номер записи")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "store_id", nullable = false)
    @Schema(description = "Магазин")
    private Store store;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL)
    @Builder.Default
    @Schema(description = "Позиции продажи")
    private List<SaleItem> items = new ArrayList<>();

    @Column(nullable = false)
    @Schema(description = "Дата и время продажи")
    private LocalDateTime soldAt;

    @ManyToOne
    @JoinColumn(name = "cashier_id", nullable = false)
    @Schema(description = "Кассир")
    private User cashier;

    public void addItem(SaleItem item) {
        items.add(item);
        item.setSale(this);
    }
}
