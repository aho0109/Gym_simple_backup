package com.matsuzaka.gs_backend.exception;

import com.matsuzaka.gs_backend.util.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 處理我們自定義的業務例外 (已知錯誤)
     */
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Void>> handleAppException(AppException ex) {
        // 只有 5xx 系列才需要 error log，4xx 只要 warn 或 info 即可
        if (ex.getStatus().is5xxServerError()) {
            log.error("AppException: ", ex);
        } else {
            log.warn("AppException: {}", ex.getMessage());
        }
        return new ResponseEntity<>(
                ApiResponse.error(ex.getStatus().value(), ex.getMessage()),
                ex.getStatus()
        );
    }

    /**
     * 處理訂單相關業務異常
     */
    @ExceptionHandler(OrderException.class)
    public ResponseEntity<ApiResponse<Void>> handleOrderException(OrderException ex) {
        log.warn("OrderException: {}", ex.getMessage());
        return new ResponseEntity<>(
                ApiResponse.error(HttpStatus.BAD_REQUEST.value(), ex.getMessage()),
                HttpStatus.BAD_REQUEST
        );
    }

    /**
     * 處理 DTO 驗證錯誤 (@Valid 失敗時)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        log.warn("Validation Failed: {}", errors);

        return new ResponseEntity<>(
                ApiResponse.error(HttpStatus.BAD_REQUEST.value(), "Input validation failed", errors),
                HttpStatus.BAD_REQUEST
        );
    }

    /**
     * 處理所有未捕捉的例外 (兜底)
     * 為了安全，生產環境可能不回傳 ex.getMessage()，但在開發階段回傳有助除錯
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGlobalException(Exception ex) {
        log.error("Unhandled Exception: ", ex);

        // 這裡可以決定是否要將 ex.getMessage() 暴露給前端
        // 為了你的要求 "保留系統給的訊息"，我們這裡回傳
        return new ResponseEntity<>(
                ApiResponse.error(
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "Internal Server Error: " + ex.getMessage()
                ),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}