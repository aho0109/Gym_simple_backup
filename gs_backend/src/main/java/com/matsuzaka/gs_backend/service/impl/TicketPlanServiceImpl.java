package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto_vo.response.TicketPlanResponse;
import com.matsuzaka.gs_backend.model.entity.Facility;
import com.matsuzaka.gs_backend.model.entity.TicketPlan;
import com.matsuzaka.gs_backend.model.mapper.TicketPlanMapper;
import com.matsuzaka.gs_backend.model.repository.TicketPlanRepository;
import com.matsuzaka.gs_backend.service.TicketPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketPlanServiceImpl implements TicketPlanService {

    private final TicketPlanRepository ticketPlanRepository;
    private final TicketPlanMapper ticketPlanMapper;

    @Override
    @Transactional(readOnly = true)
    public List<TicketPlanResponse> getActivePlans() {
        List<TicketPlan> plans = ticketPlanRepository.findByStatusOrderByFacilityAscPriceAsc(TicketPlan.Status.ACTIVE);
        return plans.stream()
                .map(ticketPlanMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketPlanResponse> getActivePlansByFacility(Facility facility) {
        List<TicketPlan> plans = ticketPlanRepository.findByFacilityAndStatusOrderByPriceAsc(facility, TicketPlan.Status.ACTIVE);
        return plans.stream()
                .map(ticketPlanMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TicketPlanResponse getPlanDetail(Long planId) {
        TicketPlan plan = ticketPlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("方案不存在"));

        return ticketPlanMapper.toResponse(plan);
    }
}
