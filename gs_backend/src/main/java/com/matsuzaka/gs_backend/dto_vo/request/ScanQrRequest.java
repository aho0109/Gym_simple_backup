package com.matsuzaka.gs_backend.dto_vo.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 掃描器掃碼請求
 */
@Data
public class ScanQrRequest {

    @NotBlank(message = "QR Code token 不可為空")
    private String qrToken;

    @NotBlank(message = "掃描器 ID 不可為空")
    private String scannerId;
}

