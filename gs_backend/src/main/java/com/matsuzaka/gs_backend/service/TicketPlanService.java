package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.model.entity.TicketPlan;
import java.util.List;
import java.util.Optional;

public interface TicketPlanService {
    List<TicketPlan> findAll();
    Optional<TicketPlan> findById(Long id);
    TicketPlan save(TicketPlan ticketPlan);
    void deleteById(Long id);
}
