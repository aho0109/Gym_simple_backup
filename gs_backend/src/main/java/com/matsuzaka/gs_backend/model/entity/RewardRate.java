package com.matsuzaka.gs_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
//@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RewardRate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 使用外部 Enum 類別 Facility
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Facility facility;

    // 內部定義 Type Enum
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 100)
    private String rule;

    @Column(nullable = false, precision = 10, scale = 1)
    private BigDecimal value;

    @CreationTimestamp
    private LocalDateTime createdTime;

    @UpdateTimestamp
    private LocalDateTime updatedTime;

    public enum Type {
        TIME_BASED,
        TICKET_BASED
    }
}