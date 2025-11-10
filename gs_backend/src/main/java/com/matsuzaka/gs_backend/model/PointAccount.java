package com.matsuzaka.gs_backend.model;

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
public class PointAccount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name="member_id", nullable = false)
    private Member member;

    @Column(nullable = false, precision = 10, scale = 1)
    private BigDecimal balance = BigDecimal.ZERO;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedTime;
}