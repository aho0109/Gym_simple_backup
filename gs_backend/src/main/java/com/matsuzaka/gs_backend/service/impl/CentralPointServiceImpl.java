package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto_vo.response.CentralPointUserInfo;
import com.matsuzaka.gs_backend.exception.BusinessException;
import com.matsuzaka.gs_backend.service.CentralPointService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * 中央點數平台 API 服務實作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CentralPointServiceImpl implements CentralPointService {

    /** TODO: code review 說
     * Creating a new RestTemplate instance as a field initializer is not recommended.
     * RestTemplate should be injected as a bean or configured with proper connection pooling and timeout settings.
     * This can lead to resource leaks and poor performance.
     * 或許可以改成注入的方式
     * 或是使用 WebClient
     */
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${oauth.central-point.api-url:http://localhost:9000}")
    private String centralPointApiUrl;

    @Override
    public CentralPointUserInfo verifyTokenAndGetUserInfo(String accessToken) {
        try {
            // 1. 準備請求
            String url = centralPointApiUrl + "/api/v1/oauth/user-info";

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Void> request = new HttpEntity<>(headers);

            // 2. 呼叫中央點數平台 API
            ResponseEntity<CentralPointUserInfo> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    CentralPointUserInfo.class
            );

            // 3. 檢查回應
            /* TODO: code review 建議
             * Catching generic Exception is too broad.
             * Consider catching specific exceptions like RestClientException or HttpClientErrorException
             * to handle different error scenarios appropriately.
             */
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                log.info("中央點數平台 Token 驗證成功：userId={}", response.getBody().getUserId());
                return response.getBody();
            } else {
                log.error("中央點數平台 Token 驗證失敗：status={}", response.getStatusCode());
                throw new BusinessException("中央點數平台 Token 驗證失敗");
            }

        } catch (Exception e) {
            log.error("呼叫中央點數平台 API 失敗", e);
            throw new BusinessException("無法連接中央點數平台，請稍後再試");
        }
    }

    @Override
    public boolean importPointsFromCentral(Long memberId, int amount) {
        try {
            // TODO: 實作點數匯入邏輯
            // 1. 呼叫中央點數平台 API，扣除中央平台的點數
            // 2. 增加運動中心的點數
            // 3. 建立點數異動記錄

            String url = centralPointApiUrl + "/api/v1/points/export";

            // 這裡只是範例，實際需要根據中央平台的 API 規格調整
            log.info("從中央點數平台匯入點數：memberId={}, amount={}", memberId, amount);

            return true;
        } catch (Exception e) {
            /* TODO: code review 建議
             * Catching generic Exception is too broad.
             * Consider catching specific exceptions like RestClientException or HttpClientErrorException
             * to handle different error scenarios appropriately.
             */
            log.error("匯入點數失敗", e);
            return false;
        }
    }

    @Override
    public boolean exportPointsToCentral(Long memberId, int amount) {
        try {
            // TODO: 實作點數匯出邏輯
            // 1. 扣除運動中心的點數
            // 2. 呼叫中央點數平台 API，增加中央平台的點數
            // 3. 建立點數異動記錄

            String url = centralPointApiUrl + "/api/v1/points/import";

            // 這裡只是範例，實際需要根據中央平台的 API 規格調整
            log.info("將點數匯出到中央點數平台：memberId={}, amount={}", memberId, amount);

            return true;
        } catch (Exception e) {
            /* TODO: code review 建議
             * Catching generic Exception is too broad.
             * Consider catching specific exceptions like RestClientException or HttpClientErrorException
             * to handle different error scenarios appropriately.
             */
            log.error("匯出點數失敗", e);
            return false;
        }
    }
}

