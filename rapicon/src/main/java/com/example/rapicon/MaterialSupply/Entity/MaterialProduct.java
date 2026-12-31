package com.example.rapicon.MaterialSupply.Entity;

import com.example.rapicon.Enum.Status;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "material_products")
@Data
public class MaterialProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendor_id", nullable = false)
    private MaterialVendor vendor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, length = 64)
    private String sku;

    private String brand;
    private String description;

    @Column(nullable = false)
    private String unit;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(precision = 5, scale = 2)
    private BigDecimal gstRate;

    private String hsnCode;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal stockQty = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal qtyStep = BigDecimal.ONE;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal minOrderQty= BigDecimal.ONE;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> specifications = new HashMap<>();
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    @Version
    @Column(nullable = false)
    private Long version;

    private Instant createdAt;
    private Instant updatedAt;

}
