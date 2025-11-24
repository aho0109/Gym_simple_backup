package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto.response.TicketPlanResponse;
import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.entity.TicketPlan;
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
    private final TicketOrderRepository ticketOrderRepository;
    private final PurchasedTicketRepository purchasedTicketRepository;
    private final AuthService authService; // 用來獲取當前登入會員

    public TicketPlanServiceImpl(TicketPlanRepository ticketPlanRepository, TicketOrderRepository ticketOrderRepository, PurchasedTicketRepository purchasedTicketRepository, AuthService authService) {
        this.ticketPlanRepository = ticketPlanRepository;
        this.ticketOrderRepository = ticketOrderRepository;
        this.purchasedTicketRepository = purchasedTicketRepository;
        this.authService = authService;
    }

    @Override
    public List<TicketPlanResponse> findAll() {
        return ticketPlanRepository.findAll().stream()
                .map(plan -> {
                    TicketPlanResponse res = new TicketPlanResponse();
                    res.setId(plan.getId());
                    res.setTitle(plan.getTitle());
                    res.setPrice(plan.getPrice());
                    res.setFacility(plan.getFacility().name());
                    res.setPeriod(plan.getPeriod());
                    res.setRewardRateValue(plan.getRewardRate().getValue());
                    return res;
                })
                .collect(Collectors.toList());
    }

    @Override
    public Optional<TicketPlanResponse> findById(Long id) {
        return ticketPlanRepository.findById(id)
                .map(plan -> {
                    TicketPlanResponse res = new TicketPlanResponse();
                    res.setId(plan.getId());
                    res.setTitle(plan.getTitle());
                    res.setPrice(plan.getPrice());
                    res.setFacility(plan.getFacility().name());
                    res.setPeriod(plan.getPeriod());
                    res.setRewardRateValue(plan.getRewardRate().getValue());
                    return res;
                });
    }

    @Override
    public TicketPlan save(TicketPlan ticketPlan) {
        return ticketPlanRepository.save(ticketPlan);
    }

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
                .map(plan -> {
                    // 這裡做 DTO 轉換 (可以使用 MapStruct 等工具簡化)
                    TicketPlanResponse res = new TicketPlanResponse();
                    res.setId(plan.getId());
                    res.setTitle(plan.getTitle());
                    res.setPrice(plan.getPrice());
                    res.setFacility(plan.getFacility().name()); // ENUM 轉 String
                    res.setPeriod(plan.getPeriod());
                    res.setRewardRateValue(plan.getRewardRate().getValue());
                    return res;
                })
                .collect(Collectors.toList());
    }

    /*@Override
    @Transactional(readOnly = true)
    public List<PurchasedTicketResponse> getMyTickets() {
        Member member = authService.getCurrentMember();
        // 實作查詢邏輯...
        return List.of(); // 暫時回傳空
    }*/
}
