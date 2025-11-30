package com.matsuzaka.gs_backend.dto_vo.request;

import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 更新票券方案請求
 */
@Data
public class UpdateTicketPlanRequest {

    private String title;

    @Min(value = 1, message = "有效天數至少為 1 天")
    private Integer period;

    @Min(value = 0, message = "價格不可為負數")
    private Integer price;

    private Long rewardRateId;
}

