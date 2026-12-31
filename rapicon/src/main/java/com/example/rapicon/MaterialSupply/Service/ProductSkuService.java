package com.example.rapicon.MaterialSupply.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductSkuService {

    private final JdbcTemplate jdbcTemplate;

    public String generateSku(String categoryCode) {

        Long sequence = jdbcTemplate.queryForObject(
                "SELECT nextval('rapicon_product_sku_seq')",
                Long.class
        );

        return String.format(
                "RAP-%s-%06d",
                categoryCode.toUpperCase(),
                sequence
        );
    }
}
