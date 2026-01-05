package com.company.erp.invoice.dto;

import com.company.erp.invoice.dto.InvoiceItemViewResponse;

import java.math.BigDecimal;
import java.util.List;

public class InvoiceViewResponse {
    public Long id;
    public String invoiceNumber;
    public String status;
    public BigDecimal subtotal;
    public BigDecimal tax;
    public BigDecimal total;
    public String createdAt;
    public List<InvoiceItemViewResponse> items;
}
