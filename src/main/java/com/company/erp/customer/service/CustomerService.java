package com.company.erp.customer.service;

import com.company.erp.common.exception.NotFoundException;
import com.company.erp.customer.dto.CustomerRequest;
import com.company.erp.customer.dto.CustomerResponse;
import com.company.erp.customer.entity.CustomerEntity;
import com.company.erp.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /**
     * Create new customer
     */
    public CustomerResponse create(CustomerRequest request) {

        CustomerEntity customer = new CustomerEntity();
        customer.setName(request.name);
        customer.setEmail(request.email);
        customer.setPhone(request.phone);
        customer.setAddress(request.address);

        CustomerEntity saved = customerRepository.save(customer);
        return toResponse(saved);
    }

    /**
     * Get all customers
     */
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAll() {

        return customerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get customer by ID
     */
    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {

        CustomerEntity customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Customer not found"));

        return toResponse(customer);
    }

    // ---------- Mapper ----------
    private CustomerResponse toResponse(CustomerEntity entity) {

        CustomerResponse res = new CustomerResponse();
        res.id = entity.getId();
        res.name = entity.getName();
        res.email = entity.getEmail();
        res.phone = entity.getPhone();
        res.address = entity.getAddress();

        return res;
    }
}
