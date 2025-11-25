package com.matsuzaka.gs_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Data
//@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketPlan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 使用外部 Enum 類別 Facility
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Facility facility;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false)
    private Integer period;

    @Column(nullable = false)
    private Integer price;

    @ManyToOne
    @JoinColumn(name = "reward_rate_id", nullable = false)
    private RewardRate rewardRate;

    // 使用內部定義 Status Enum
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ACTIVE;

    @CreationTimestamp
    private LocalDateTime createdTime;

    @UpdateTimestamp
    private LocalDateTime updatedTime;

    public enum Status {
        ACTIVE,
        INACTIVE }
}