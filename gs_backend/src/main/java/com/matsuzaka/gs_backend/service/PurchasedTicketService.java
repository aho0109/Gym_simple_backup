package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.dto_vo.response.PurchasedTicketResponse;
import com.matsuzaka.gs_backend.model.entity.Facility;

import java.util.List;

/**
 * 已購票券服務介面
 */
public interface PurchasedTicketService {

    /**
     * 查詢我的所有票券
     */
    List<PurchasedTicketResponse> getMyTickets(Long memberId);

    /**
     * 查詢我在特定場域的票券
     */
    List<PurchasedTicketResponse> getMyTicketsByFacility(Long memberId, Facility facility);

    /**
     * 查詢我在特定場域、特定狀態的票券
     */
    List<PurchasedTicketResponse> getMyTicketsByFacilityAndStatus(
            Long memberId, Facility facility, String status);

    /**
     * 暫停票券（將 ACTIVE 改為 INACTIVE）
     */
    void pauseTicket(Long ticketId, Long memberId);

    /**
     * 恢復票券（將 INACTIVE 改為 ACTIVE）
     */
    void resumeTicket(Long ticketId, Long memberId);

    /**
     * 查詢單張票券詳情
     */
    PurchasedTicketResponse getTicketDetail(Long ticketId, Long memberId);
}
