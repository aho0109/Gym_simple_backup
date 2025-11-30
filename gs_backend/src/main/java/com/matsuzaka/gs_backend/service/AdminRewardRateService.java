package com.matsuzaka.gs_backend.service;
}
    void deleteRewardRate(Long rateId);
     */
     * 刪除回饋比率
    /**

    List<RewardRateResponse> getAllRewardRatesList();
     */
     * 查詢所有回饋比率（列表）
    /**

    Page<RewardRateResponse> getAllRewardRates(Pageable pageable);
     */
     * 查詢所有回饋比率（分頁）
    /**

    RewardRateResponse updateRewardRate(Long rateId, UpdateRewardRateRequest request);
     */
     * 更新回饋比率
    /**

    RewardRateResponse createRewardRate(CreateRewardRateRequest request);
     */
     * 建立回饋比率
    /**

public interface AdminRewardRateService {
 */
 * 管理者 - 回饋比率管理服務
/**

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import com.matsuzaka.gs_backend.dto_vo.response.RewardRateResponse;
import com.matsuzaka.gs_backend.dto_vo.request.UpdateRewardRateRequest;
import com.matsuzaka.gs_backend.dto_vo.request.CreateRewardRateRequest;


