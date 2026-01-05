package com.company.erp.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class SalesOrderRequest {

    @NotBlank
    public String customerName;

    @NotEmpty
    public List<Item> items;

    public static class Item {
        @NotNull
        public Long productId;

        @NotNull
        public Integer quantity;
    }
}
