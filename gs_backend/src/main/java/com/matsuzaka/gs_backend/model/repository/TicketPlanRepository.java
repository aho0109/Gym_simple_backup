package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.TicketPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketPlanRepository extends JpaRepository<TicketPlan, Long> {

    List<TicketPlan> findByStatus(String status);
}
