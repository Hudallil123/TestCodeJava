package com.example.TestCode.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ProductDashboard {

    private String name;

    private BigDecimal price;

}
