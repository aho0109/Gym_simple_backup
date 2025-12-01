package com.matsuzaka.gs_backend.dto_vo.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 點數帳戶回應
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PointAccountResponse {
    private Long id;
    private BigDecimal balance;
    private LocalDateTime lastUpdated;
    private LocalDateTime createdTime;
}

