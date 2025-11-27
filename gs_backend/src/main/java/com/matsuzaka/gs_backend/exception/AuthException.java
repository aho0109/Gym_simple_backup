package com.matsuzaka.gs_backend.exception;

import org.springframework.http.HttpStatus;

// 3. 認證授權錯誤 (401) - Token 失效、密碼錯誤
public class AuthException extends AppException {
    public AuthException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}
