package com.matsuzaka.gs_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "member")
@Data // Lombok 會自動生成 getter、setter、toString、equals 和 hashCode 方法
//@Builder
@NoArgsConstructor // Lombok 會自動生成無參數的建構子
@AllArgsConstructor // Lombok 會自動生成包含所有參數的建構子
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, length = 20, unique = true)
    private String phone;

    @Column(nullable = false, length = 100, unique = true)
    private String email;

    @Column(length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    // @CreationTimestamp 會在實體首次持久化到資料庫時自動設置 createdTime
    // 因此在 service 或 controller 中通常不需要手動設定此欄位
    // 可以省去一行程式碼（例如 ticketOrder.setCreatedTime(LocalDateTime.now())）
    // 如果有特殊需求（如自訂時間），則需手動處理。
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdTime;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedTime;

    // MySQL 中 BOOLEAN 在實際儲存層通常是 TINYINT(1)（或在某些組態下為 BIT(1)），會以 0/1 表示。Hibernate / JPA 會自動做對應，通常不需要手動轉換。
    // 注意兩點：
    // 實體欄位使用原始型別 boolean 並給預設值 true，在 persist 時會寫入資料庫為 1（true）。
    // 若希望資料庫層也有預設值（CREATE TABLE 時生效），可以在 @Column 加上 columnDefinition = "BOOLEAN DEFAULT TRUE"。否則 DB 的 DEFAULT 只會在 INSERT 未提供該欄位時生效，而 JPA 通常會帶入實體的欄位值。
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private boolean isEnabled = true;

    public enum Role {
        ROLE_USER,
        ROLE_ADMIN
    }
}
