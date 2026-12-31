package com.example.rapicon.MaterialSupply.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductStockUpdateResponse {

    private Long productId;
    private String name;
    private BigDecimal stockQty;
}
