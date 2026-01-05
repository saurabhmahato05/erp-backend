package com.company.erp.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class GrnRequest {

    @NotBlank
    public String supplierName;

    @NotNull
    public Long purchaseOrderId;

    @NotEmpty
    public List<Item> items;

    public static class Item {
        @NotNull
        public Long productId;

        @NotNull
        @Min(1)
        public Integer quantity;
    }
}
