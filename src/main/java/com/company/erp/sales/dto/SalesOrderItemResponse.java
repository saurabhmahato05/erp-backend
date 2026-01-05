package com.company.erp.sales.dto;

import java.math.BigDecimal;

public class SalesOrderItemResponse {
    public Long productId;
    public String productName;
    public Integer quantity;
    public BigDecimal unitPrice;
    public BigDecimal lineTotal;
}
