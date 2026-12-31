package com.example.rapicon.MaterialSupply.Entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "category")
@Data
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer categoryId;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String categoryCode;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;
}
