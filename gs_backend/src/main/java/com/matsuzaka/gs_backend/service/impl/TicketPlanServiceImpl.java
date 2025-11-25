package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto.response.PurchasedTicketResponse;
import com.matsuzaka.gs_backend.dto.response.TicketPlanResponse;
import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.entity.PurchasedTicket;
import com.matsuzaka.gs_backend.model.entity.TicketPlan;
import com.matsuzaka.gs_backend.model.mapper.TicketPlanMapper;
import com.matsuzaka.gs_backend.model.repository.PurchasedTicketRepository;
import com.matsuzaka.gs_backend.model.repository.TicketOrderRepository;
import com.matsuzaka.gs_backend.model.repository.TicketPlanRepository;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.TicketPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TicketPlanServiceImpl implements TicketPlanService {

    private final TicketPlanRepository ticketPlanRepository;
    private final PurchasedTicketRepository purchasedTicketRepository;
    private final AuthService authService; // 用來獲取當前登入會員
    private final TicketPlanMapper ticketPlanMapper;


    public TicketPlanServiceImpl(TicketPlanRepository ticketPlanRepository, TicketOrderRepository ticketOrderRepository, PurchasedTicketRepository purchasedTicketRepository, AuthService authService, TicketPlanMapper ticketPlanMapper) {
        this.ticketPlanRepository = ticketPlanRepository;
        this.purchasedTicketRepository = purchasedTicketRepository;
        this.authService = authService;
        this.ticketPlanMapper = ticketPlanMapper;
    }

    /**
     * 查詢所有票券方案。
     * @return 所有票券方案列表
     */
    @Override
    public List<TicketPlanResponse> findAll() {
        return ticketPlanRepository.findAll().stream()
                .map(ticketPlanMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * 根據 ID 查詢票券方案。
     * @param id 票券方案 ID
     * @return 票券方案（如果存在）
     */
    @Override
    public Optional<TicketPlanResponse> findById(Long id) {
        return ticketPlanRepository.findById(id)
                .map(ticketPlanMapper::toResponse);
    }

    /**
     * 保存或更新票券方案。
     * @param ticketPlan 票券方案實體
     * @return 保存後的票券方案
     */
    @Override
    public TicketPlan save(TicketPlan ticketPlan) {
        return ticketPlanRepository.save(ticketPlan);
    }

    /**
     * 根據 ID 刪除票券方案。
     * @param id 票券方案 ID
     */
    /** TODO: 刪除前需確認是否有相關訂單存在 */
    @Override
    public void deleteById(Long id) {
        ticketPlanRepository.deleteById(id);
    }

    /**
     * 查詢所有上架中的方案
     */
    @Override
    @Transactional(readOnly = true)
    public List<TicketPlanResponse> getActivePlans() {
        return ticketPlanRepository.findByStatus("ACTIVE").stream()
                .map(ticketPlanMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchasedTicketResponse> getMyTickets() {
        // 1. 取得當前會員 ID
        Long memberId = authService.getCurrentMemberReference().getId();

        // 2. 查詢資料庫 (需要在 Repository 實作此方法)
        // List<PurchasedTicket> findByMemberIdOrderByPaymentTimeDesc(Long memberId);
        List<PurchasedTicket> tickets = purchasedTicketRepository.findByMemberIdOrderByPaymentTimeDesc(memberId);

        // 3. 轉換為 DTO
        return tickets.stream()
                .map(ticketPlanMapper::toResponse)
                .collect(Collectors.toList());
    }
}
