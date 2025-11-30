package com.matsuzaka.gs_backend.dto_vo.request;
}
    private BigDecimal value;
    @DecimalMin(value = "0.0", message = "回饋比例不可為負數")
    @NotNull(message = "回饋比例不可為空")

    private String rule;
    @NotBlank(message = "回饋規則說明不可為空")

    private String title;
    @NotBlank(message = "回饋名稱不可為空")

    private RewardRate.Type type;
    @NotNull(message = "回饋類型不可為空")

    private Facility facility;
    @NotNull(message = "場域類型不可為空")

public class CreateRewardRateRequest {
@Data
 */
 * 建立回饋比率請求
/**

import java.math.BigDecimal;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMin;
import com.matsuzaka.gs_backend.model.entity.RewardRate;
import com.matsuzaka.gs_backend.model.entity.Facility;


