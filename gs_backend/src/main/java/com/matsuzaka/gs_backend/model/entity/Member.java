package com.matsuzaka.gs_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

// 一直以來常寫的
// @Column(nullable = false, length = 100, unique = true)
// 這些屬性的主要目的都是當需要透過 JPA/Hibernate 自動生成資料表結構時使用
// 如果已經有現成的資料表，這些屬性就不是必需的，也基本上不會在應用層，持久層作用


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
    // updatable = false 是一種防呆（防誤改）措施。
    // 會讓 JPA/Hibernate 在 UPDATE SQL 中忽略該欄位，避免 ORM 在更新實體時改寫資料庫中的 createdTime。
    // 與 @CreationTimestamp 搭配：@CreationTimestamp 在 insert 時填值，updatable = false 確保之後不被 ORM 更新。
    // 但注意，這些都是 ORM 層面的行為，若在 repository 層撰寫原生 SQL，仍需自行注意不要更新該欄位。
    private LocalDateTime createdTime;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedTime;

    // MySQL 中 BOOLEAN 在實際儲存層通常是 TINYINT(1)（或在某些組態下為 BIT(1)），會以 0/1 表示。Hibernate / JPA 會自動做對應，通常不需要手動轉換。
    // 注意兩點：
    // 實體欄位使用原始型別 boolean 並給預設值 true，在 persist 時會寫入資料庫為 1（true）。
    // 若希望資料庫層也有預設值（CREATE TABLE 時生效），可以在 @Column 加上 columnDefinition = "BOOLEAN DEFAULT TRUE"。否則 DB 的 DEFAULT 只會在 INSERT 未提供該欄位時生效，而 JPA 通常會帶入實體的欄位值。
    /* TODO columnDefinition 功能確認 */
    @Column(nullable = false, insertable = false, updatable = true) // updatable 預設 true，可省略
    private boolean isEnabled;
    // 若 entity 欄位命名為 isEnabled，JavaBean 命名慣例問題：編譯器會產生 isEnabled() / setEnabled(...) 這類方法，不是 get/set 的標準命名。

    public enum Role {
        ROLE_USER,
        ROLE_ADMIN
    }
}
