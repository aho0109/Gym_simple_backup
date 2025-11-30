package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.dto_vo.response.TicketPlanResponse;
import com.matsuzaka.gs_backend.model.entity.Facility;

import java.util.List;

/**
 * 票券方案服務介面
 */
public interface TicketPlanService {

    /**
     * 查詢所有上架中的方案
     */
    List<TicketPlanResponse> getActivePlans();

    /**
     * 查詢特定場域的上架方案
     */
    List<TicketPlanResponse> getActivePlansByFacility(Facility facility);

    /**
     * 查詢單個方案詳情
     */
    TicketPlanResponse getPlanDetail(Long planId);
}
