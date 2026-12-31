package com.example.rapicon.MaterialSupply.DTO;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.Map;

@Data
public class ProductUpdateRequest {

    @NotBlank
    private String name;
    @NotBlank
    private String brand;
    @NotBlank
    private String category;

    private String sku;
    private String description;
    private String hsnCode;

    @NotBlank
    private String unit;

    private BigDecimal gstRate;
    private BigDecimal minOrderQty;

    private Map<String, Object> specifications;
}
