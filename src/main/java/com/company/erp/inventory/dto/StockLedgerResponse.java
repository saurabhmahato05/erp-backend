package com.company.erp.inventory.dto;

public class StockLedgerResponse {

    public Long id;
    public Long productId;
    public String productName;

    public Integer changeQty;
    public Integer resultingStock;

    public String referenceType;
    public Long referenceId;

    public String remarks;
    public String createdAt;
}
