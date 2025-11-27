package com.matsuzaka.gs_backend.exception;

import org.springframework.http.HttpStatus;

// 2. 業務邏輯錯誤 (400) - 例如：餘額不足、票券重複
public class BusinessException extends AppException {
    public BusinessException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
