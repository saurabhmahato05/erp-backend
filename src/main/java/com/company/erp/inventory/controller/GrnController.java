package com.company.erp.inventory.controller;

import com.company.erp.inventory.dto.GrnRequest;
import com.company.erp.inventory.dto.GrnResponse;
import com.company.erp.inventory.service.GrnService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grns")
public class GrnController {

    private final GrnService service;

    public GrnController(GrnService service) {
        this.service = service;
    }

    @PreAuthorize("hasAnyRole('ADMIN','INVENTORY','PURCHASE')")
    @PostMapping
    public ResponseEntity<GrnResponse> create(
            @Valid @RequestBody GrnRequest req) {

        return ResponseEntity.ok(service.create(req));
    }
}
