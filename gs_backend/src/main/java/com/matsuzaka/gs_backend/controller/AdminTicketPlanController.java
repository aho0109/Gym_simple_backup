package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.dto_vo.request.CreateTicketPlanRequest;
import com.matsuzaka.gs_backend.dto_vo.request.UpdateTicketPlanRequest;
import com.matsuzaka.gs_backend.dto_vo.response.TicketPlanResponse;
import com.matsuzaka.gs_backend.service.AdminTicketPlanService;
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

/**
 * 管理者 - 票券方案管理控制器
 */
@RestController
@RequestMapping("/api/v1/admin/ticket-plans")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminTicketPlanController {

    private final AdminTicketPlanService adminTicketPlanService;

    /**
     * 建立票券方案
     */
    @PostMapping
    public ResponseEntity<ApiResponse<TicketPlanResponse>> createPlan(
            @Valid @RequestBody CreateTicketPlanRequest request) {
        TicketPlanResponse response = adminTicketPlanService.createPlan(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 更新票券方案
     */
    @PutMapping("/{planId}")
    public ResponseEntity<ApiResponse<TicketPlanResponse>> updatePlan(
            @PathVariable Long planId,
            @Valid @RequestBody UpdateTicketPlanRequest request) {
        TicketPlanResponse response = adminTicketPlanService.updatePlan(planId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 上架方案
     */
    @PostMapping("/{planId}/activate")
    public ResponseEntity<ApiResponse<String>> activatePlan(@PathVariable Long planId) {
        adminTicketPlanService.activatePlan(planId);
        return ResponseEntity.ok(ApiResponse.success("方案已上架"));
    }

    /**
     * 下架方案
     */
    @PostMapping("/{planId}/deactivate")
    public ResponseEntity<ApiResponse<String>> deactivatePlan(@PathVariable Long planId) {
        adminTicketPlanService.deactivatePlan(planId);
        return ResponseEntity.ok(ApiResponse.success("方案已下架"));
    }

    /**
     * 查詢所有方案（包含下架的）
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<TicketPlanResponse>>> getAllPlans(
            @PageableDefault(size = 20, sort = "createdTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<TicketPlanResponse> plans = adminTicketPlanService.getAllPlans(pageable);
        return ResponseEntity.ok(ApiResponse.success(plans));
    }

    /**
     * 刪除方案
     */
    @DeleteMapping("/{planId}")
    public ResponseEntity<ApiResponse<String>> deletePlan(@PathVariable Long planId) {
        adminTicketPlanService.deletePlan(planId);
        return ResponseEntity.ok(ApiResponse.success("方案已刪除"));
    }
}

