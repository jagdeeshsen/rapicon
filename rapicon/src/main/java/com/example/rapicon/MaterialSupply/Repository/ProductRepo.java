package com.example.rapicon.MaterialSupply.Repository;

import com.example.rapicon.Enum.Status;
import com.example.rapicon.MaterialSupply.Entity.MaterialProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface ProductRepo extends JpaRepository<MaterialProduct, Long> {

    @Query("SELECT p FROM MaterialProduct p WHERE p.category.categoryId = :categoryId")
    Page<MaterialProduct> findByCategoryId(
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );

    Page<MaterialProduct> findByStatus(Status status, Pageable pageable);
    Page<MaterialProduct> findByVendorId(Long vendorId, Pageable pageable);

    boolean existsBySkuIgnoreCase(String sku);
}
