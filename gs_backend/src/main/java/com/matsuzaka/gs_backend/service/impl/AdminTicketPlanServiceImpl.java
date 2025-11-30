package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto_vo.request.CreateTicketPlanRequest;
import com.matsuzaka.gs_backend.dto_vo.request.UpdateTicketPlanRequest;
import com.matsuzaka.gs_backend.dto_vo.response.TicketPlanResponse;
import com.matsuzaka.gs_backend.exception.BusinessException;
import com.matsuzaka.gs_backend.model.entity.RewardRate;
import com.matsuzaka.gs_backend.model.entity.TicketPlan;
import com.matsuzaka.gs_backend.model.mapper.TicketPlanMapper;
import com.matsuzaka.gs_backend.model.repository.RewardRateRepository;
import com.matsuzaka.gs_backend.model.repository.TicketOrderRepository;
import com.matsuzaka.gs_backend.model.repository.TicketPlanRepository;
import com.matsuzaka.gs_backend.service.AdminTicketPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminTicketPlanServiceImpl implements AdminTicketPlanService {

    private final TicketPlanRepository ticketPlanRepository;
    private final RewardRateRepository rewardRateRepository;
    private final TicketOrderRepository ticketOrderRepository;
    private final TicketPlanMapper ticketPlanMapper;

    @Override
    @Transactional
    public TicketPlanResponse createPlan(CreateTicketPlanRequest request) {
        // 驗證回饋比率是否存在
        RewardRate rewardRate = rewardRateRepository.findById(request.getRewardRateId())
                .orElseThrow(() -> new BusinessException("回饋比率不存在"));

        // 建立票券方案
        TicketPlan plan = new TicketPlan();
        plan.setFacility(request.getFacility());
        plan.setTitle(request.getTitle());
        plan.setPeriod(request.getPeriod());
        plan.setPrice(request.getPrice());
        plan.setRewardRate(rewardRate);
        plan.setStatus(TicketPlan.Status.ACTIVE);

        TicketPlan savedPlan = ticketPlanRepository.save(plan);
        return ticketPlanMapper.toResponse(savedPlan);
    }

    @Override
    @Transactional
    public TicketPlanResponse updatePlan(Long planId, UpdateTicketPlanRequest request) {
        TicketPlan plan = ticketPlanRepository.findById(planId)
                .orElseThrow(() -> new BusinessException("方案不存在"));

        // 更新欄位（只更新非 null 的欄位）
        if (request.getTitle() != null) {
            plan.setTitle(request.getTitle());
        }
        if (request.getPeriod() != null) {
            plan.setPeriod(request.getPeriod());
        }
        if (request.getPrice() != null) {
            plan.setPrice(request.getPrice());
        }
        if (request.getRewardRateId() != null) {
            RewardRate rewardRate = rewardRateRepository.findById(request.getRewardRateId())
                    .orElseThrow(() -> new BusinessException("回饋比率不存在"));
            plan.setRewardRate(rewardRate);
        }

        TicketPlan updatedPlan = ticketPlanRepository.save(plan);
        return ticketPlanMapper.toResponse(updatedPlan);
    }

    @Override
    @Transactional
    public void activatePlan(Long planId) {
        TicketPlan plan = ticketPlanRepository.findById(planId)
                .orElseThrow(() -> new BusinessException("方案不存在"));

        plan.setStatus(TicketPlan.Status.ACTIVE);
        ticketPlanRepository.save(plan);
    }

    @Override
    @Transactional
    public void deactivatePlan(Long planId) {
        TicketPlan plan = ticketPlanRepository.findById(planId)
                .orElseThrow(() -> new BusinessException("方案不存在"));

        plan.setStatus(TicketPlan.Status.INACTIVE);
        ticketPlanRepository.save(plan);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TicketPlanResponse> getAllPlans(Pageable pageable) {
        Page<TicketPlan> plans = ticketPlanRepository.findAll(pageable);
        return plans.map(ticketPlanMapper::toResponse);
    }

    @Override
    @Transactional
    public void deletePlan(Long planId) {
        TicketPlan plan = ticketPlanRepository.findById(planId)
                .orElseThrow(() -> new BusinessException("方案不存在"));

        // 檢查是否有相關訂單
        boolean hasOrders = ticketOrderRepository.findAll().stream()
                .anyMatch(order -> order.getTicketPlan().getId().equals(planId));

        if (hasOrders) {
            throw new BusinessException("此方案已有相關訂單，無法刪除。建議改為下架。");
        }

        ticketPlanRepository.delete(plan);
    }
}

