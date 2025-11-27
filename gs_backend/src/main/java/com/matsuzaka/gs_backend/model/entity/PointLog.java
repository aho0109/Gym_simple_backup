package com.matsuzaka.gs_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
//@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointLog {
    @Id
    @Column(length = 36)
    private String id;

    @ManyToOne
    @JoinColumn(name = "point_account_id", nullable = false)
    private PointAccount pointAccount;

    // 使用內部定義 Type Enum
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    @Column(nullable = false, precision = 10, scale = 1)
    private BigDecimal amount;

    @Column(nullable = false, precision = 10, scale = 1)
    private BigDecimal balanceAfter;

    @Column(length = 255)
    private String description;

    @ManyToOne
    @JoinColumn(name = "related_ticket_order_id")
    private TicketOrder relatedTicketOrder;

    @ManyToOne
    @JoinColumn(name = "related_entry_log_id")
    private EntryLog relatedEntryLog;

    @Column(length = 100)
    private String centralTransactionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    @CreationTimestamp
    private LocalDateTime createdTime;

    @UpdateTimestamp
    private LocalDateTime updatedTime;


    /* TODO: 資料庫不用你在程式裡加引號：使用 @Enumerated(EnumType.STRING) 時，
        JPA 會把 enum.name() 當字串存入資料庫。
        如果你需要儲存小寫或自訂字串（例如 "import"），要另外實作 AttributeConverter 或在 enum 裡加欄位並做轉換。*/
    // 這裏的 enum 因為 PointLog 是唯一使用它們的實體，所以直接放在這裡定義。
    public enum Type {
        REWARD_PURCHASE("購買票券獲得點數"),
        REWARD_ENTRY("進場使用設施獲得點數"),
        IMPORT("點數匯入"),
        REDEEM("點數兌換"),
        EXPORT("點數匯出"),
        SYSTEM_ADJUSTMENT("系統調整");

        private final String description;

        Type(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum Status {
        PENDING,
        COMPLETED,
        FAILED
    }


    // =========================================================================
    // ⭐ 靜態工廠方法 (Static Factory Methods)
    // =========================================================================

    /**
     * 建立「點數折抵 (Redeem)」的日誌
     * 強制邏輯：
     * 1. 類型為 REDEEM
     * 2. 金額轉為負數
     * 3. 記錄當下帳戶餘額 (balanceAfter)
     * 4. 預設狀態 COMPLETED (預扣成功)
     *
     * @param pointAccount 已扣款後的帳戶物件 (getBalance() 應為最新餘額)
     * @param pointRedeemedBig 扣除的點數 (正數)
     * @param description 描述
     */
    public static PointLog createRedeemLog(PointAccount pointAccount, BigDecimal pointRedeemedBig, String description) {
        // 📝 寫入點數日誌 (REDEEM - PENDING)
        // 狀態設為 PENDING，因為訂單還沒付款成功。
        // 如果訂單過期取消，需要有排程器把這筆 PENDING 的 REDEEM 沖正 (退還點數)。
        // 或者：簡單起見，這裡直接視為 COMPLETED (因為 DB 餘額已經扣了)。
        // 若訂單取消，觸發退款流程把點數加回來。這裡我們採用「預扣 (COMPLETED)」模式。
        PointLog log = new PointLog();
        log.setId(UUID.randomUUID().toString()); // 在這裡生成 ID，方便 Service 層若需要使用
        log.setPointAccount(pointAccount);
        log.setType(Type.REDEEM);
        log.setAmount(pointRedeemedBig.negate()); // 核心邏輯：折抵永遠是負數
        log.setBalanceAfter(pointAccount.getBalance()); // 記錄快照：異動後的餘額
        log.setDescription("購買票券折抵預扣: " + description);
        log.setStatus(Status.COMPLETED); // 預扣視為完成

        return log;
    }
}