package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.dto_vo.response.QrCodeResponse;
import com.matsuzaka.gs_backend.model.entity.Facility;
import com.matsuzaka.gs_backend.model.entity.QrInfo;

/**
 * QR Code 服務介面
 */
public interface QrInfoService {

    /**
     * 產生一次性 QR Code
     * @param memberId 會員 ID
     * @param facility 場域類型
     * @return QR Code 回應（包含 token）
     */
    QrCodeResponse generateQrCode(Long memberId, Facility facility);

    /**
     * 驗證 QR Code 是否有效
     * @param token QR Code token (UUID)
     * @return QrInfo 實體
     * @throws com.matsuzaka.gs_backend.exception.BusinessException 如果 token 無效、過期或已使用
     */
    QrInfo validateQrCode(String token);

    /**
     * 標記 QR Code 為已使用
     * @param token QR Code token
     */
    void markAsUsed(String token);
}
