package com.example.rapicon.MaterialSupply.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ProductPriceUpdateResponse {

    private Long productId;
    private String name;
    private BigDecimal price;
    private BigDecimal previousPrice;
}
