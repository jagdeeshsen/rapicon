package com.example.rapicon.MaterialSupply.DTO;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;

@Data
public class ProductRequest {
    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Brand is required")
    private String brand;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Unit is required")
    private String unit;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal price;

    @NotBlank(message = "GST rate is required")
    private BigDecimal gstRate;

    @NotBlank(message = "HSN code is required")
    private String hsnCode;

    @DecimalMin("0.0")
    private BigDecimal stockQty;
    private BigDecimal minOrderQty;
    private BigDecimal qtyStep;

    private Map<String, Object> specifications;
}
