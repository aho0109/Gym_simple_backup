package com.matsuzaka.gs_backend.dto_vo.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 掃碼成功回應
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScanResultResponse {

    /**
     * 成功訊息
     */
    private String message;

    /**
     * 會員姓名
     */
    private String memberName;

    /**
     * 進場記錄 ID (進場時返回，離場時也返回)
     */
    private Long entryLogId;

    /**
     * 使用分鐘數 (僅離場時有值)
     */
    private Integer minutes;

    /**
     * 獲得點數 (僅離場時有值)
     */
    private BigDecimal pointReward;
}

