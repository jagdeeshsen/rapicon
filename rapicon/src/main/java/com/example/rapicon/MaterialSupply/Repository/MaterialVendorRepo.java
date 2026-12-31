package com.example.rapicon.MaterialSupply.Repository;

import com.example.rapicon.MaterialSupply.Entity.MaterialVendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialVendorRepo extends JpaRepository<MaterialVendor, Long> {

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    MaterialVendor findByUsername(String username);
}
