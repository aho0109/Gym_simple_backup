package com.matsuzaka.gs_backend.dto_vo.request;

import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 更新回饋比率請求
 */
@Data
public class UpdateRewardRateRequest {

    private String title;

    private String rule;

    @DecimalMin(value = "0.0", message = "回饋比例不可為負數")
    private BigDecimal value;
}

