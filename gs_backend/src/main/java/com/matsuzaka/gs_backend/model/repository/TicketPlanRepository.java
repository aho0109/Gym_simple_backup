package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.TicketPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketPlanRepository extends JpaRepository<TicketPlan, Long> {
}
