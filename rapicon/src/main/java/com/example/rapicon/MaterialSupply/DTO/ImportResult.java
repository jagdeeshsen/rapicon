package com.example.rapicon.MaterialSupply.DTO;

import java.util.List;

public record ImportResult (int total, int imported, int failed, List<RowError> errors){
    public record RowError(int row, String sku, String message){}
}
