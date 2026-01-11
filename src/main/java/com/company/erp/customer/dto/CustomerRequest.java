package com.company.erp.customer.dto;

import jakarta.validation.constraints.NotBlank;

public class CustomerRequest {

    @NotBlank
    public String name;

    public String email;
    public String phone;
    public String address;
}
