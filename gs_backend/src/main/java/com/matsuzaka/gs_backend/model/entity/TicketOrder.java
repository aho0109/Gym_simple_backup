package com.matsuzaka.gs_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.*;
import org.hibernate.generator.EventType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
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

    // 使用外部 Enum 類別 Facility
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Facility facility;

    // 使用內部 Enum 類別 Status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    // Formula 的真正用途是：當你的資料庫沒有 is_pending 欄位，而你想在 Java 實體中「憑空」創造一個衍生的、唯讀的屬性時。
    // 這是 Hibernate 的虛擬計算欄位，不在資料庫中存儲值，每次查詢時動態計算。適合純粹的應用層邏輯，避免額外存儲空間。
    //@Formula("CASE WHEN status='PENDING' THEN 1 ELSE NULL END")
    //@Column(name = "is_pending", insertable = false, updatable = false)
    //private Integer isPending;

    // 依賴資料庫觸發器或計算欄位生成值，欄位會在每次載入時更新。適合資料庫層面處理的場景，但需要確保資料庫支援。
    @Column(name = "is_pending", insertable = false, updatable = false)
    @Generated(event = {EventType.INSERT, EventType.UPDATE}) // 這是 Hibernate 註解
    private Boolean isPending; // 注意，這裡使用 Boolean 不是 boolean，因為資料庫回傳 1 或 NULL，要能處理 null 值

    @Column(name = "expire_time", nullable = false)
    private LocalDateTime expireTime;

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


    // =========================================================================
    // ⭐ 靜態工廠方法 (Static Factory Method) - 領域邏輯封裝
    // =========================================================================
    public static TicketOrder create(Member member, TicketPlan plan, int pointRedeemed) {
        // =================================================================
        // 📸 資料快照 (Snapshotting)
        // 職責：將 TicketPlan (模板) 的數據複製到 TicketOrder (歷史紀錄)
        // 即使未來 Plan 漲價或修改回饋率，這張 Order 的數據永遠不會變
        // =================================================================
        TicketOrder order = new TicketOrder();
        // 1. 關聯設定
        order.setMember(member);
        order.setTicketPlan(plan); // 僅關聯 ID，方便追溯來源
        order.setFacility(plan.getFacility()); // 用於併發鎖，觸發 UNIQUE KEY 檢查
        // 2. 快照 (Snapshot) 價格與費率
        order.setOriginPrice(plan.getPrice());
        order.setRewardRate(plan.getRewardRate());
        order.setOriginalRewardRateValue(plan.getRewardRate().getValue());
        // 3. 金額計算邏輯
        order.setPointRedeemed(pointRedeemed);
        int calculatedFinalAmount = plan.getPrice() - pointRedeemed; // 計算實付金額
        order.setFinalAmount(calculatedFinalAmount);

        // 4. 計算預期回饋 (公式：原價 * 回饋率)
        // 使用 BigDecimal 避免浮點數誤差，結果四捨五入到小數點一位
        BigDecimal priceDecimal = new BigDecimal(plan.getPrice());
        BigDecimal reward = priceDecimal.multiply(plan.getRewardRate().getValue()).setScale(1, RoundingMode.HALF_UP);
        order.setPointReward(reward);

        // 5. 初始狀態設定
        order.setStatus(Status.PENDING);
        // 6. 設定過期時間 (15 分鐘後)
        order.setExpireTime(LocalDateTime.now().plusMinutes(15));

        return order;
    }
}