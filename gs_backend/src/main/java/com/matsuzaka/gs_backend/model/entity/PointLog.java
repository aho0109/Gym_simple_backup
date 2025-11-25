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
        REWARD_PURCHASE, // 購買票券獲得點數
        REWARD_ENTRY, // 進場使用設施獲得點數
        IMPORT, // 點數匯入(從中央點數平台)
        REDEEM, // 點數兌換(運動中心內部消費時)
        EXPORT, // 點數匯出(到中央點數平台)
        SYSTEM_ADJUSTMENT // 系統調整(管理員手動增減點數)
    }

    public enum Status {
        PENDING,
        COMPLETED,
        FAILED
    }
}