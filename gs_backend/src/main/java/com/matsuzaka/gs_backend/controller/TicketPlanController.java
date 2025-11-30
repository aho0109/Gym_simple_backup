package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.dto_vo.response.TicketPlanResponse;
import com.matsuzaka.gs_backend.model.entity.Facility;
import com.matsuzaka.gs_backend.service.TicketPlanService;
import com.matsuzaka.gs_backend.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 票券方案控制器（使用者端）
 */
@RestController
@RequestMapping("/api/v1/ticket-plans")
@RequiredArgsConstructor
public class TicketPlanController {

    private final TicketPlanService ticketPlanService;

    /**
     * 查詢所有上架方案
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<TicketPlanResponse>>> getActivePlans() {
        List<TicketPlanResponse> plans = ticketPlanService.getActivePlans();
        return ResponseEntity.ok(ApiResponse.success(plans));
    }

    /**
     * 查詢特定場域的上架方案
     */
    @GetMapping("/facility/{facility}")
    public ResponseEntity<ApiResponse<List<TicketPlanResponse>>> getPlansByFacility(
            @PathVariable Facility facility) {
        List<TicketPlanResponse> plans = ticketPlanService.getActivePlansByFacility(facility);
        return ResponseEntity.ok(ApiResponse.success(plans));
    }

    /**
     * 查詢單個方案詳情
     */
    @GetMapping("/{planId}")
    public ResponseEntity<ApiResponse<TicketPlanResponse>> getPlanDetail(
            @PathVariable Long planId) {
        TicketPlanResponse plan = ticketPlanService.getPlanDetail(planId);
        return ResponseEntity.ok(ApiResponse.success(plan));
    }
}
