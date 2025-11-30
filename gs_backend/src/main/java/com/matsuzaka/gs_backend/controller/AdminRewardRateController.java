package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.dto_vo.request.CreateRewardRateRequest;
import com.matsuzaka.gs_backend.dto_vo.request.UpdateRewardRateRequest;
import com.matsuzaka.gs_backend.dto_vo.response.RewardRateResponse;
import com.matsuzaka.gs_backend.service.AdminRewardRateService;
import com.matsuzaka.gs_backend.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理者 - 回饋比率管理控制器
 */
@RestController
@RequestMapping("/api/v1/admin/reward-rates")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminRewardRateController {

    private final AdminRewardRateService adminRewardRateService;

    /**
     * 建立回饋比率
     */
    @PostMapping
    public ResponseEntity<ApiResponse<RewardRateResponse>> createRewardRate(
            @Valid @RequestBody CreateRewardRateRequest request) {
        RewardRateResponse response = adminRewardRateService.createRewardRate(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 更新回饋比率
     */
    @PutMapping("/{rateId}")
    public ResponseEntity<ApiResponse<RewardRateResponse>> updateRewardRate(
            @PathVariable Long rateId,
            @Valid @RequestBody UpdateRewardRateRequest request) {
        RewardRateResponse response = adminRewardRateService.updateRewardRate(rateId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 查詢所有回饋比率（分頁）
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<RewardRateResponse>>> getAllRewardRates(
            @PageableDefault(size = 20, sort = "createdTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<RewardRateResponse> rates = adminRewardRateService.getAllRewardRates(pageable);
        return ResponseEntity.ok(ApiResponse.success(rates));
    }

    /**
     * 查詢所有回饋比率（列表）
     */
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<RewardRateResponse>>> getAllRewardRatesList() {
        List<RewardRateResponse> rates = adminRewardRateService.getAllRewardRatesList();
        return ResponseEntity.ok(ApiResponse.success(rates));
    }

    /**
     * 刪除回饋比率
     */
    @DeleteMapping("/{rateId}")
    public ResponseEntity<ApiResponse<String>> deleteRewardRate(@PathVariable Long rateId) {
        adminRewardRateService.deleteRewardRate(rateId);
        return ResponseEntity.ok(ApiResponse.success("回饋比率已刪除"));
    }
}

