package com.matsuzaka.gs_backend.dto_vo.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * QR Code 產生回應
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QrCodeResponse {

    /**
     * QR Code token (UUID)
     * 前端使用此 token 生成 QR Code 圖片
     */
    private String token;

    /**
     * 發行時間
     */
    private LocalDateTime issuedTime;

    /**
     * 過期時間
     */
    private LocalDateTime expireTime;

    /**
     * 剩餘秒數
     */
    private Long remainingSeconds;
}

