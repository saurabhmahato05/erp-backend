package com.company.erp.sales.controller;

import com.company.erp.sales.dto.SalesOrderListResponse;
import com.company.erp.sales.dto.SalesOrderRequest;
import com.company.erp.sales.dto.SalesOrderResponse;
import com.company.erp.sales.dto.SalesOrderViewResponse;
import com.company.erp.sales.service.SalesOrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales-orders")
public class SalesOrderController {

    private final SalesOrderService service;

    public SalesOrderController(SalesOrderService service) {
        this.service = service;
    }

    @PreAuthorize("hasRole('SALES')")
    @PostMapping
    public ResponseEntity<SalesOrderResponse> create(
            @Valid @RequestBody SalesOrderRequest req) {

        return ResponseEntity.ok(service.create(req));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/approve")
    public ResponseEntity<Void> approve(@PathVariable Long id) {
        service.approve(id);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/dispatch")
    public ResponseEntity<Void> dispatch(@PathVariable Long id) {
        service.dispatch(id);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN','SALES')")
    @GetMapping
    public ResponseEntity<List<SalesOrderListResponse>> list() {
        return ResponseEntity.ok(service.listAll());
    }

    @PreAuthorize("hasAnyRole('ADMIN','SALES')")
    @GetMapping("/{id}")
    public ResponseEntity<SalesOrderViewResponse> view(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.getById(id));
    }


}
