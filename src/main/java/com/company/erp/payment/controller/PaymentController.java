package com.company.erp.payment.controller;

import com.company.erp.payment.dto.PaymentRequest;
import com.company.erp.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT')")
    @PostMapping("/invoice/{invoiceId}")
    public ResponseEntity<Void> pay(
            @PathVariable Long invoiceId,
            @Valid @RequestBody PaymentRequest req) {

        service.pay(invoiceId, req);
        return ResponseEntity.ok().build();
    }
}
