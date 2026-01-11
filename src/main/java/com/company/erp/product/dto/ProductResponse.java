package com.company.erp.product.dto;

import jakarta.persistence.Column;

import java.math.BigDecimal;

public class ProductResponse {

    public Long id;
    public String name;
    public String sku;
    public BigDecimal unitPrice;
    public Integer reorderLevel;

    @Column(nullable = false)
    public Integer currentStock = 0;
}
