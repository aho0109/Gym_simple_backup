package com.matsuzaka.gs_backend.dto_vo.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 訂單建立成功回傳--回傳DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long orderId;
    private Integer amount;
    private String status; // "PENDING"
    private LocalDateTime expireTime;
    // 這裡通常會回傳綠界 (ECPay) 需要的 Form Data 或付款連結
    private String paymentUrl;
}