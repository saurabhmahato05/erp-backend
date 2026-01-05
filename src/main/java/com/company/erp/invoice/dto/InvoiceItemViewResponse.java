package com.company.erp.invoice.dto;

import java.math.BigDecimal;

public class InvoiceItemViewResponse {
    public Long productId;
    public String productName;
    public Integer quantity;
    public BigDecimal unitPrice;
    public BigDecimal lineTotal;
}
