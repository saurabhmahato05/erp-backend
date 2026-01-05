package com.company.erp.inventory.controller;

import com.company.erp.inventory.dto.StockLedgerResponse;
import com.company.erp.inventory.service.StockLedgerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stock-ledger")
public class StockLedgerController {

    private final StockLedgerService service;

    public StockLedgerController(StockLedgerService service) {
        this.service = service;
    }

    @PreAuthorize("hasAnyRole('ADMIN','INVENTORY')")
    @GetMapping
    public ResponseEntity<List<StockLedgerResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PreAuthorize("hasAnyRole('ADMIN','INVENTORY')")
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<StockLedgerResponse>> getByProduct(
            @PathVariable Long productId) {

        return ResponseEntity.ok(service.getByProduct(productId));
    }
}
