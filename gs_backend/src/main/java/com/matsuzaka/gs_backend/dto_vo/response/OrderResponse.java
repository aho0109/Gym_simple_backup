package com.matsuzaka.gs_backend.dto_vo.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 訂單回應 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long orderId;
    private Long ticketPlanId;
    private String ticketPlanTitle;
    private String facility; // GYM / SWIM

    private Integer originPrice;
    private Integer pointRedeemed;
    private Integer finalAmount;
    private String pointReward; // 使用 String 避免前端精度問題

    private String status; // PENDING / PAID / CANCELLED / REFUNDED
    private LocalDateTime createdTime;
    private LocalDateTime expireTime;

    // 支付相關（僅在建立訂單時返回）
    private String paymentUrl;
}