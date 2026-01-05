package com.company.erp.common;

import java.time.LocalDateTime;

public class ApiError {

    public int status;
    public String message;
    public LocalDateTime timestamp;

    public ApiError(int status, String message) {
        this.status = status;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
}
