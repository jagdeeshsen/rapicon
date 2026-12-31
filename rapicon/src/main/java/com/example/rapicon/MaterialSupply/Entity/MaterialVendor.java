package com.example.rapicon.MaterialSupply.Entity;


import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Entity
@Data
public class MaterialVendor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String businessName;

    @Column(nullable = false)
    private String since;

    @Column(nullable = false)
    private String businessAddress;

    private String gstNumber;
    private String panCard;
    private String accountNumber;
    private String ifscNumber;
    private String branchName;
    private String bankName;

    private boolean isActive;

    private Instant createdAt;
}
