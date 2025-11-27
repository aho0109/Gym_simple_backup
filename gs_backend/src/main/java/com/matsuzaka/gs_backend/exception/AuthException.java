package com.matsuzaka.gs_backend.exception;

import org.springframework.http.HttpStatus;

// 3. 認證授權錯誤 (401/403)
public class AuthException extends AppException {
    public AuthException(HttpStatus status, String message) {
        super(status, message);
    }
}
