package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.dto_vo.response.PurchasedTicketResponse;
import com.matsuzaka.gs_backend.model.entity.Facility;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.PurchasedTicketService;
import com.matsuzaka.gs_backend.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 已購票券控制器
 * 提供使用者管理自己的票券
 */
@RestController
@RequestMapping("/api/v1/purchased-tickets")
@RequiredArgsConstructor
public class PurchasedTicketController {

    private final PurchasedTicketService purchasedTicketService;
    private final AuthService authService;

    /**
     * 查詢我的所有票券
     */
    @GetMapping("/my-tickets")
    public ResponseEntity<ApiResponse<List<PurchasedTicketResponse>>> getMyTickets() {
        Long memberId = authService.getCurrentMemberId();
        List<PurchasedTicketResponse> tickets = purchasedTicketService.getMyTickets(memberId);
        return ResponseEntity.ok(ApiResponse.success(tickets));
    }

    /**
     * 查詢我在特定場域的票券
     * 可選參數：status (ACTIVE, INACTIVE, EXPIRED)
     */
    @GetMapping("/my-tickets/{facility}")
    public ResponseEntity<ApiResponse<List<PurchasedTicketResponse>>> getMyTicketsByFacility(
            @PathVariable Facility facility,
            @RequestParam(required = false) String status) {

        Long memberId = authService.getCurrentMemberId();
        List<PurchasedTicketResponse> tickets;

        if (status != null && !status.isBlank()) {
            tickets = purchasedTicketService.getMyTicketsByFacilityAndStatus(memberId, facility, status);
        } else {
            tickets = purchasedTicketService.getMyTicketsByFacility(memberId, facility);
        }

        return ResponseEntity.ok(ApiResponse.success(tickets));
    }

    /**
     * 查詢單張票券詳情
     */
    @GetMapping("/{ticketId}")
    public ResponseEntity<ApiResponse<PurchasedTicketResponse>> getTicketDetail(
            @PathVariable Long ticketId) {

        Long memberId = authService.getCurrentMemberId();
        PurchasedTicketResponse ticket = purchasedTicketService.getTicketDetail(ticketId, memberId);

        return ResponseEntity.ok(ApiResponse.success(ticket));
    }

    /**
     * 暫停票券（將 ACTIVE 改為 INACTIVE）
     */
    @PostMapping("/{ticketId}/pause")
    public ResponseEntity<ApiResponse<String>> pauseTicket(@PathVariable Long ticketId) {
        Long memberId = authService.getCurrentMemberId();
        purchasedTicketService.pauseTicket(ticketId, memberId);
        return ResponseEntity.ok(ApiResponse.success("票券已暫停"));
    }

    /**
     * 恢復票券（將 INACTIVE 改為 ACTIVE）
     */
    @PostMapping("/{ticketId}/resume")
    public ResponseEntity<ApiResponse<String>> resumeTicket(@PathVariable Long ticketId) {
        Long memberId = authService.getCurrentMemberId();
        purchasedTicketService.resumeTicket(ticketId, memberId);
        return ResponseEntity.ok(ApiResponse.success("票券已恢復"));
    }
}
