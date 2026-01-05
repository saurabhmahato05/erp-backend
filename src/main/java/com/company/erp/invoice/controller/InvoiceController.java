package com.company.erp.invoice.controller;

import com.company.erp.invoice.dto.InvoiceResponse;
import com.company.erp.invoice.dto.InvoiceViewResponse;
import com.company.erp.invoice.service.InvoiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT')")
    @PostMapping("/sales-order/{salesOrderId}")
    public ResponseEntity<InvoiceResponse> generate(
            @PathVariable Long salesOrderId) {

        return ResponseEntity.ok(service.generate(salesOrderId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT')")
    @GetMapping("/{id}")
    public ResponseEntity<InvoiceViewResponse> view(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

}
