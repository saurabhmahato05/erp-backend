package com.company.erp.customer.controller;

import com.company.erp.customer.dto.CustomerRequest;
import com.company.erp.customer.dto.CustomerResponse;
import com.company.erp.customer.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * Create Customer
     * Allowed Roles: SALES, ADMIN
     */
    @PreAuthorize("hasAnyRole('SALES','ADMIN')")
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CustomerRequest request) {

        return ResponseEntity.ok(customerService.create(request));
    }

    /**
     * View All Customers
     * Allowed Roles: SALES, ADMIN
     */
    @PreAuthorize("hasAnyRole('SALES','ADMIN')")
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        return ResponseEntity.ok(customerService.getAll());
    }

    /**
     * View Customer by ID
     * Allowed Roles: SALES, ADMIN
     */
    @PreAuthorize("hasAnyRole('SALES','ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @PathVariable Long id) {

        return ResponseEntity.ok(customerService.getById(id));
    }
}
