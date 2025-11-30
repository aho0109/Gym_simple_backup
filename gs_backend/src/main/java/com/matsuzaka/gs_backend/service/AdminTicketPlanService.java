package com.matsuzaka.gs_backend.service;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import com.matsuzaka.gs_backend.dto_vo.response.TicketPlanResponse;
import com.matsuzaka.gs_backend.dto_vo.request.UpdateTicketPlanRequest;
import com.matsuzaka.gs_backend.dto_vo.request.CreateTicketPlanRequest;

/**
 * 管理者 - 票券方案管理服務
 */
public interface AdminTicketPlanService {

    /* 刪除方案（需檢查是否有相關訂單） */
    void deletePlan(Long planId);

    /* 查詢所有方案（分頁） */
    Page<TicketPlanResponse> getAllPlans(Pageable pageable);

    /* 下架方案 */
    void deactivatePlan(Long planId);

    /* 上架方案 */
    void activatePlan(Long planId);

    /* 更新票券方案 */
    TicketPlanResponse updatePlan(Long planId, UpdateTicketPlanRequest request);

    /* 建立票券方案 */
    TicketPlanResponse createPlan(CreateTicketPlanRequest request);

}




