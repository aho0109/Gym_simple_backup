package com.matsuzaka.gs_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
//@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchasedTicket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ticket_order_id", nullable = false)
    private TicketOrder ticketOrder;

    @ManyToOne
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne
    @JoinColumn(name = "ticket_plan_id", nullable = false)
    private TicketPlan ticketPlan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Facility facility;

    @Column(nullable = false)
    private LocalDateTime paymentTime;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate expireDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    public enum Status {
        INACTIVE,
        ACTIVE,
        EXPIRED,
        CANCELLED
    }

    // =========================================================================
    // ⭐ 靜態工廠方法 (Static Factory Method)
    // =========================================================================
    public static PurchasedTicket createActive(TicketOrder order, LocalDateTime paymentTime) {
        PurchasedTicket ticket = new PurchasedTicket();

        // 關聯設定
        ticket.setTicketOrder(order);
        ticket.setMember(order.getMember());
        ticket.setTicketPlan(order.getTicketPlan());
        ticket.setFacility(order.getFacility()); // 冗餘欄位，方便查詢

        ticket.setPaymentTime(paymentTime);

        // 設定效期邏輯
        // 規則：購買當下即生效
        LocalDate startDate = LocalDate.now();
        ticket.setStartDate(startDate);

        // 規則：到期日 = start_date + period (天數)
        // 例如：1月1日買，period=30 -> 1月31日到期 (或 1/1 + 30 = 1/31，具體看業務定義包含還是不包含)
        int periodDays = order.getTicketPlan().getPeriod();
        ticket.setExpireDate(startDate.plusDays(periodDays));

        ticket.setStatus(Status.ACTIVE);

        return ticket;
    }
}