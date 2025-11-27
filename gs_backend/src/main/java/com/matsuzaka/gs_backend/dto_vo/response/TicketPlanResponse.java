package com.matsuzaka.gs_backend.dto_vo.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 票券方案回應--回傳DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketPlanResponse {
    private Long id;
    private String facility; // "GYM" or "SWIM"
    private String title;
    private Integer period; // 天數
    private Integer price;
    private BigDecimal rewardRateValue; // 顯示回饋率 (e.g., 0.2)
    private String status;
}