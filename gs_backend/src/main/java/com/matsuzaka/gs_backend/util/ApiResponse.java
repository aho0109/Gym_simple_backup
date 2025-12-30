package com.matsuzaka.gs_backend.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) // 如果 apiData 是 null，就不回傳該欄位
public class ApiResponse<T> {

    private boolean success;
    private int code;       // 自定義狀態碼或 HTTP 狀態碼
    private String message; // 給前端顯示的訊息 (或除錯訊息)
    private T apiData;         // 實際 payload
    private LocalDateTime timestamp;

    // 私有建構子，強迫使用靜態方法
    private ApiResponse(boolean success, int code, String message, T apiData) {
        this.success = success;
        this.code = code;
        this.message = message;
        this.apiData = apiData;
        this.timestamp = LocalDateTime.now();
    }

    // --- 成功回應 ---

    public static <T> ApiResponse<T> success(T apiData) {
        return new ApiResponse<>(true, 200, "Success(有apiData)", apiData);
    }

    public static <T> ApiResponse<T> success(String message, T apiData) {
        return new ApiResponse<>(true, 200, message, apiData);
    }

    // 無回傳值的成功 (例如 delete)
    public static ApiResponse<Void> success() {
        return new ApiResponse<>(true, 200, "Success(無apiData)", null);
    }

    // --- 失敗回應 (給 GlobalExceptionHandler 用) ---

    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(false, code, message, null);
    }

    public static <T> ApiResponse<T> error(int code, String message, T apiData) {
        return new ApiResponse<>(false, code, message, apiData);
    }
}
