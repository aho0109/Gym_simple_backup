package com.matsuzaka.gs_backend.service;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import com.matsuzaka.gs_backend.dto_vo.response.RewardRateResponse;
import com.matsuzaka.gs_backend.dto_vo.request.UpdateRewardRateRequest;
import com.matsuzaka.gs_backend.dto_vo.request.CreateRewardRateRequest;

/**
 * 管理者 - 回饋比率管理服務
 */
public interface AdminRewardRateService {

    /* 刪除回饋比率 */
    void deleteRewardRate(Long rateId);

    /* 查詢所有回饋比率（列表） */
    List<RewardRateResponse> getAllRewardRatesList();

    /* 查詢所有回饋比率（分頁） */
    Page<RewardRateResponse> getAllRewardRates(Pageable pageable);

    /* 更新回饋比率 */
    RewardRateResponse updateRewardRate(Long rateId, UpdateRewardRateRequest request);

    /* 建立回饋比率 */
    RewardRateResponse createRewardRate(CreateRewardRateRequest request);
}




