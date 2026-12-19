package ru.university.retailstore.model;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "product_photos")
@Getter @Setter @NoArgsConstructor
public class ProductPhoto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false)
    @JoinColumn(name = "product_id", unique = true, nullable = false)
    private Product product;
    @Column(nullable = false)
    private String contentType;
    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] data;
}
