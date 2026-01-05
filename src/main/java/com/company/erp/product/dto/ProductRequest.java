package com.company.erp.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class ProductRequest {

    @NotBlank
    public String name;

    @NotBlank
    public String sku;

    @NotNull
    public BigDecimal unitPrice;

    public Integer reorderLevel;
}
