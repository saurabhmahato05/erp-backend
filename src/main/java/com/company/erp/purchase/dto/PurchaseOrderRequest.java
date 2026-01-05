package com.company.erp.purchase.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PurchaseOrderRequest {

    @NotBlank
    public String supplierName;

    public LocalDate expectedDeliveryDate;

    @NotEmpty
    public List<Item> items;

    public static class Item {
        public Long productId;
        public Integer quantity;
        public BigDecimal unitPrice;
    }
}
