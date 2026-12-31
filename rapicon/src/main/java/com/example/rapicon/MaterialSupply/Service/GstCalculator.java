package com.example.rapicon.MaterialSupply.Service;


import java.math.BigDecimal;
import java.math.RoundingMode;

final class GstCalculator {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    static BigDecimal calculateTotalGst(BigDecimal price, BigDecimal qty, BigDecimal rate){
        BigDecimal taxable = price.multiply(qty).setScale(2, RoundingMode.HALF_UP);
        return taxable.multiply(rate).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

}
