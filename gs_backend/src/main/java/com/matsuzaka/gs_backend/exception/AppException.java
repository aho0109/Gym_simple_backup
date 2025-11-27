package com.matsuzaka.gs_backend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 應用程式全域自定義例外基底
 */
@Getter
public class AppException extends RuntimeException {

    private final HttpStatus status; // 對應的 HTTP 狀態碼
    private final String message;    // 給前端的錯誤訊息

    public AppException(HttpStatus status, String message) {
        super(message);
        this.status = status;
        this.message = message;
    }

    public AppException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.message = message;
    }
}