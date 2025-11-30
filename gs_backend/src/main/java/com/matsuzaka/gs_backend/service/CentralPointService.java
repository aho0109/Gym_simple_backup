package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.dto_vo.response.CentralPointUserInfo;

/**
 * 中央點數平台 API 服務
 * 負責與中央點數平台進行通訊
 */
public interface CentralPointService {

    /**
     * 驗證中央點數平台的 Access Token 並取得使用者資訊
     *
     * @param accessToken 中央點數平台的 Access Token
     * @return 使用者資訊
     */
    CentralPointUserInfo verifyTokenAndGetUserInfo(String accessToken);

    /**
     * 從中央點數平台匯入點數
     *
     * @param memberId 運動中心會員 ID
     * @param amount   要匯入的點數
     * @return 是否成功
     */
    boolean importPointsFromCentral(Long memberId, int amount);

    /**
     * 將點數匯出到中央點數平台
     *
     * @param memberId 運動中心會員 ID
     * @param amount   要匯出的點數
     * @return 是否成功
     */
    boolean exportPointsToCentral(Long memberId, int amount);

}
