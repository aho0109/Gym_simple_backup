package com.matsuzaka.gs_backend.exception;

import org.springframework.http.HttpStatus;

// 1. 資源不存在 (404)
public class ResourceNotFoundException extends AppException {
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(HttpStatus.NOT_FOUND, String.format("%s not found with %s : '%s'", resourceName, fieldName, fieldValue));
    }
}
