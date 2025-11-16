package org.local.edi.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.local.edi.enums.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "products",
    indexes = {
        @Index(name = "idx_product_code", columnList = "code", unique = true),
        @Index(name = "idx_product_name", columnList = "name")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    // ---------- 1) Primary Key ----------
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ---------- 2) Business Identifiers ----------
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 2500)
    private String description;

    // ---------- 3) Pricing ----------
    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal basePrice;

    @Column(precision = 15, scale = 2)
    private BigDecimal discountAmount;

    @Column(precision = 5, scale = 2)
    private BigDecimal discountRate;

    @Column(length = 3)
    private String currency;

    // ---------- 4) Stock / Inventory ----------
    private Integer stockQuantity;
    private Integer stockMinimum;
    private Integer stockMaximum;

    // ---------- 5) Product Characteristics ----------
    private Double weight;
    private Double height;
    private Double width;
    private Double depth;

    @Column(length = 100)
    private String brand;

    @Column(length = 100)
    private String category;

    // ---------- 6) Status ----------
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ProductStatus status;

    // ---------- 7) Dates ----------
    private LocalDate manufacturingDate;
    private LocalDate expiryDate;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ---------- 8) Flags ----------
    private Boolean isActive;
    private Boolean isTaxable;

    // ---------- 9) Administrative ----------
    @Column(length = 50)
    private String createdBy;

    @Column(length = 50)
    private String updatedBy;

    // ---------- 10) Lifecycle Callbacks ----------
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.isActive = (this.isActive == null) ? Boolean.TRUE : this.isActive;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
