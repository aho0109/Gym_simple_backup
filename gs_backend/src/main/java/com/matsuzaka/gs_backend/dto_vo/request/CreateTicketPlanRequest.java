package com.matsuzaka.gs_backend.dto_vo.request;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import com.matsuzaka.gs_backend.model.entity.Facility;

/**
 * 建立票券方案請求
 */

@Data
public class CreateTicketPlanRequest {
    private Long rewardRateId;
    @NotNull(message = "回饋比率 ID 不可為空")

    private Integer price;
    @Min(value = 0, message = "價格不可為負數")
    @NotNull(message = "價格不可為空")

    private Integer period;
    @Min(value = 1, message = "有效天數至少為 1 天")
    @NotNull(message = "有效天數不可為空")

    private String title;
    @NotBlank(message = "方案名稱不可為空")

    @NotNull(message = "場域類型不可為空")
    private Facility facility;
}



