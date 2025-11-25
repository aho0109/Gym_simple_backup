package com.matsuzaka.gs_backend.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 建立訂單請求--請求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {
    private Long ticketPlanId;
    // 不需要 memberId，因為會從 Token 拿
    private Integer pointRedeemed;
}
