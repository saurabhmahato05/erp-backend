package com.company.erp.auth.dto;

import java.util.List;

public class LoginResponse {

    public String token;
    public String email;
    public List<String> roles;

    public LoginResponse(String token, String email, List<String> roles) {
        this.token = token;
        this.email = email;
        this.roles = roles;
    }
}
