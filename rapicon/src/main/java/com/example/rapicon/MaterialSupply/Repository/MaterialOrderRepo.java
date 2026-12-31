package com.example.rapicon.MaterialSupply.Repository;

import com.example.rapicon.MaterialSupply.Entity.MaterialOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialOrderRepo extends JpaRepository<MaterialOrder, Long> {

    Optional<MaterialOrder> findByUserIdAndIdempotencyKey(Long userId, String idempotencyKey);
}
