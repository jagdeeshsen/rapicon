package com.example.rapicon.DTO;

import com.example.rapicon.Models.CartItem;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@RequiredArgsConstructor
public class OrderRequestDTO {

    private  Long userId;
    private BigDecimal totalAmount;
    private List<CartItem> cartList;
    private int totalInstallments;
    private BigDecimal installmentAmount;
}
