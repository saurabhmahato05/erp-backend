package com.company.erp.invoice.dto;

import java.math.BigDecimal;

public class InvoiceResponse {
    public Long id;
    public String invoiceNumber;
    public BigDecimal subtotal;
    public BigDecimal tax;
    public BigDecimal total;
    public String status;
}
