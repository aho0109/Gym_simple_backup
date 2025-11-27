package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.dto_vo.response.PurchasedTicketResponse;
import com.matsuzaka.gs_backend.dto_vo.response.TicketPlanResponse;
import com.matsuzaka.gs_backend.model.entity.TicketPlan;
import java.util.List;
import java.util.Optional;

public interface TicketPlanService {
    List<TicketPlanResponse> findAll();
    Optional<TicketPlanResponse> findById(Long id);
    TicketPlan save(TicketPlan ticketPlan);
    void deleteById(Long id);

    /**
     * 查詢所有上架中的方案
     */
    List<TicketPlanResponse> getActivePlans();

    /**
     * 查詢當前登入會員擁有的票券
     */
    List<PurchasedTicketResponse> getMyTickets();
}
