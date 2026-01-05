package com.company.erp.sales.dto;

import com.company.erp.sales.dto.SalesOrderItemResponse;

import java.math.BigDecimal;
import java.util.List;

public class SalesOrderViewResponse {

    public Long id;
    public String customerName;
    public String status;
    public BigDecimal totalAmount;
    public List<SalesOrderItemResponse> items;
}
