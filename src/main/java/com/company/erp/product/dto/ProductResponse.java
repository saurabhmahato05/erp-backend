package com.company.erp.product.dto;

import java.math.BigDecimal;

public class ProductResponse {

    public Long id;
    public String name;
    public String sku;
    public BigDecimal unitPrice;
    public Integer reorderLevel;
}
