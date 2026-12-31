package com.example.rapicon.MaterialSupply.Repository;

import com.example.rapicon.MaterialSupply.Entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepo extends JpaRepository<Category, Integer> {

    Category findByName(String name);
    boolean existsByName(String name);

    Optional<Category> findByNameIgnoreCase(String name);
}
