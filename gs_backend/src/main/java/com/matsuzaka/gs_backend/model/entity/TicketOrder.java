package com.matsuzaka.gs_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
//@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne
    @JoinColumn(name = "ticket_plan_id", nullable = false)
    private TicketPlan ticketPlan;

    @Column(nullable = false)
    private Integer originPrice;

    @ManyToOne
    @JoinColumn(name = "reward_rate_id", nullable = false)
    private RewardRate rewardRate;

    @Column(nullable = false, precision = 10, scale = 1)
    private BigDecimal originalRewardRateValue;

    @Column(nullable = false)
    private Integer pointRedeemed;

    @Column(nullable = false)
    private Integer finalAmount;

    @Column(nullable = false, precision = 10, scale = 1)
    private BigDecimal pointReward;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    @CreationTimestamp
    private LocalDateTime createdTime;

    @UpdateTimestamp
    private LocalDateTime updatedTime;

    public enum Status {
        PENDING,
        PAID,
        CANCELLED,
        REFUNDED
    }
}