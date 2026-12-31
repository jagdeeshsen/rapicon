package com.example.rapicon.MaterialSupply.DTO;

import com.example.rapicon.MaterialSupply.Entity.Category;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponse {

    private Long productId;
    private Category category;
    private String name;
    private String sku;
    private String brand;
    private String description;
    private String unit;
    private BigDecimal price;
    private BigDecimal gstRate;
    private String hsnCode;
    private BigDecimal stockQty;
    private BigDecimal minOrderQty;

    private Map<String, Object> specifications;
    private String imageUrl;
}
