package com.matsuzaka.gs_backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Data
//@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketPlan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RewardRate.Facility facility;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false)
    private Integer period;

    @Column(nullable = false)
    private Integer price;

    @ManyToOne
    @JoinColumn(name = "reward_rate_id", nullable = false)
    private RewardRate rewardRate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.active;

    @CreationTimestamp
    private LocalDateTime createdTime;

    @UpdateTimestamp
    private LocalDateTime updatedTime;

    public enum Status { active, inactive }
}