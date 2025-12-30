package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.TicketOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketOrderRepository extends JpaRepository<TicketOrder, Long> {

    /**
     * 查詢會員的訂單（分頁，按建立時間倒序）
     */
    Page<TicketOrder> findByMemberIdOrderByCreatedTimeDesc(Long memberId, Pageable pageable);

    /**
     * 查詢會員的所有訂單（按建立時間倒序）
     */
    List<TicketOrder> findByMemberIdOrderByCreatedTimeDesc(Long memberId);

    /**
     * 查詢會員特定狀態的訂單
     */
    List<TicketOrder> findByMemberIdAndStatusOrderByCreatedTimeDesc(Long memberId, TicketOrder.Status status);

    /**
     * 查詢特定狀態且過期時間早於指定時間的訂單（用於定時任務）
     */
    List<TicketOrder> findByStatusAndExpireTimeBefore(TicketOrder.Status status, LocalDateTime expireTime);
}
