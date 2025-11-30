package com.matsuzaka.gs_backend.service;
}
    void deletePlan(Long planId);
     */
     * 刪除方案（需檢查是否有相關訂單）
    /**

    Page<TicketPlanResponse> getAllPlans(Pageable pageable);
     */
     * 查詢所有方案（包含下架的）
    /**

    void deactivatePlan(Long planId);
     */
     * 下架方案
    /**

    void activatePlan(Long planId);
     */
     * 上架方案
    /**

    TicketPlanResponse updatePlan(Long planId, UpdateTicketPlanRequest request);
     */
     * 更新票券方案
    /**

    TicketPlanResponse createPlan(CreateTicketPlanRequest request);
     */
     * 建立票券方案
    /**

public interface AdminTicketPlanService {
 */
 * 管理者 - 票券方案管理服務
/**

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import com.matsuzaka.gs_backend.dto_vo.response.TicketPlanResponse;
import com.matsuzaka.gs_backend.dto_vo.request.UpdateTicketPlanRequest;
import com.matsuzaka.gs_backend.dto_vo.request.CreateTicketPlanRequest;


