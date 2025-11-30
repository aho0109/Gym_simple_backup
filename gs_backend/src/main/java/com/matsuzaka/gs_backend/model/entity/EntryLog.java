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
public class EntryLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne
    @JoinColumn(name = "ticket_id", nullable = false)
    private PurchasedTicket ticket;

    // Enum 定義應該在 domain 關聯最小的地方（通常是自己的 Entity 內，或專門有 Enum 檔案）
    // 這理採用後者，是將 Facility 獨立成一個 Enum 類別，這樣可以在多個實體間共享。
    // 適合當設施類型在系統中多處使用時，提高代碼重用性和一致性。
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Facility facility;

    @ManyToOne
    @JoinColumn(name = "entry_qr_info_id", nullable = false)
    private QrInfo entryQrInfo;

    @Column(nullable = false)
    private LocalDateTime entryTime;

    @ManyToOne
    @JoinColumn(name = "exit_qr_info_id")
    private QrInfo exitQrInfo;

    private LocalDateTime exitTime;

    private Integer minutes;

    @ManyToOne
    @JoinColumn(name = "reward_rate_id")
    private RewardRate rewardRate;

    @Column(precision = 10, scale = 1)
    private BigDecimal pointReward;

    @Column(nullable = false)
    private Boolean pointIssued = false;

    @CreationTimestamp
    private LocalDateTime createdTime;

    @UpdateTimestamp
    private LocalDateTime updatedTime;
}
