package com.matsuzaka.gs_backend.exception;

import org.springframework.http.HttpStatus;

// 1. 資源不存在 (404)
public class ResourceNotFoundException extends AppException {
    // 支援單一訊息字串 (配合 Service 目前的寫法)
    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }

    // (可選) 保留詳細版建構子，若未來需要更結構化的錯誤訊息
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(HttpStatus.NOT_FOUND, String.format("%s not found with %s : '%s'", resourceName, fieldName, fieldValue));
    }
}
