package com.example.rapicon.MaterialSupply.DTO;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

@Data
public class OrderRequest {

    @Positive(message = "Discount amount must be positive")
    private BigDecimal discount;

    @NotEmpty(message = "Billing address is required")
    private Address billingAddress;

    @NotEmpty(message = "Shipping address is required")
    private Address shippingAddress;

    @Positive
    private String buyerGstin;
}
