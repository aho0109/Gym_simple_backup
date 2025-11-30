package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.Facility;
import com.matsuzaka.gs_backend.model.entity.TicketPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketPlanRepository extends JpaRepository<TicketPlan, Long> {

    /**
     * 查詢特定狀態的方案
     */
    List<TicketPlan> findByStatus(TicketPlan.Status status);

    /**
     * 查詢特定場域的上架方案
     */
    List<TicketPlan> findByFacilityAndStatusOrderByPriceAsc(Facility facility, TicketPlan.Status status);

    /**
     * 查詢所有上架方案（按場域和價格排序）
     */
    List<TicketPlan> findByStatusOrderByFacilityAscPriceAsc(TicketPlan.Status status);
}
