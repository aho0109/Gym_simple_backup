package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.model.entity.TicketPlan;
import com.matsuzaka.gs_backend.model.repository.TicketPlanRepository;
import com.matsuzaka.gs_backend.service.TicketPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TicketPlanServiceImpl implements TicketPlanService {

    @Autowired
    private TicketPlanRepository ticketPlanRepository;

    @Override
    public List<TicketPlan> findAll() {
        return ticketPlanRepository.findAll();
    }

    @Override
    public Optional<TicketPlan> findById(Long id) {
        return ticketPlanRepository.findById(id);
    }

    @Override
    public TicketPlan save(TicketPlan ticketPlan) {
        return ticketPlanRepository.save(ticketPlan);
    }

    @Override
    public void deleteById(Long id) {
        ticketPlanRepository.deleteById(id);
    }
}
