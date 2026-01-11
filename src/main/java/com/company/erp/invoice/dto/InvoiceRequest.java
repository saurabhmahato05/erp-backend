package com.company.erp.invoice.dto;

import jakarta.validation.constraints.NotNull;

public class InvoiceRequest {

    @NotNull
    public Long salesOrderId;
}
