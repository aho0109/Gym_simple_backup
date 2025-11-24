package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.Facility;
import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.entity.PurchasedTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchasedTicketRepository extends JpaRepository<PurchasedTicket, Long> {

    /**
     * 🔍 關鍵業務檢查方法
     * 用於 TicketOrderService 建立訂單前。
     * 檢查該會員、該設施，是否已有處於指定狀態清單（例如 ACTIVE, INACTIVE）的票券。
     */
    boolean existsByMemberAndFacilityAndStatusIn(
            Member member,
            Facility facility,
            Collection<PurchasedTicket.Status> statuses
    );

    /**
     * 用於查詢「我的票券」列表
     */
    List<PurchasedTicket> findByMemberIdOrderBypaymentTimeDesc(Long memberId);

    /**
     * 🔍 未來「進出場 API」會用到的核心查詢
     * 找出會員在特定設施的「有效」票券
     * 條件：ACTIVE 且 未過期 (expireDate >= 今天)
     */
    @Query("SELECT p FROM PurchasedTicket p WHERE p.member.id = :memberId AND p.facility = :facility AND p.status = 'ACTIVE' AND p.expireDate >= :today")
    Optional<PurchasedTicket> findValidTicket(
            @Param("memberId") Long memberId,
            @Param("facility") Facility facility,
            @Param("today") LocalDate today
    );


}
