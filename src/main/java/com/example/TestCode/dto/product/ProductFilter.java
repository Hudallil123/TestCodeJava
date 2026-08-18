package com.example.TestCode.dto.product;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductFilter {

    private String name;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;

    private Integer stock;

}