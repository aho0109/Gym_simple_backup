package com.matsuzaka.gs_backend.dto_vo.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 回饋比率回應
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RewardRateResponse {

    private Long id;
    private String facility;
    private String type;
    private String title;
    private String rule;
    private BigDecimal value;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}

