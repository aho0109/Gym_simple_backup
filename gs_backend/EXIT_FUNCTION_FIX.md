# 出場功能錯誤修復報告

## 🐛 問題描述

**錯誤訊息**:
```
org.springframework.dao.IncorrectResultSizeDataAccessException: 
Query did not return a unique result: 3 results were returned
```

**發生位置**: `processExit()` 方法

**原因**: 
- Repository 查詢方法 `findUncompletedEntry()` 返回了多筆記錄
- 應該只返回一筆（最新的未完成進場記錄）
- 但實際返回了 3 筆記錄

---

## 🔍 根本原因分析

### 問題 1: 查詢方法設計不當

**原本的查詢**:
```java
@Query("SELECT e FROM EntryLog e WHERE e.member.id = :memberId 
       AND e.facility = :facility AND e.exitTime IS NULL 
       ORDER BY e.entryTime DESC")
Optional<EntryLog> findUncompletedEntry(Long memberId, Facility facility);
```

**問題**:
- 這個查詢會返回**所有**符合條件的記錄（可能多筆）
- 但 `Optional<EntryLog>` 只能包含**一筆**記錄
- 當有多筆時，會拋出 `IncorrectResultSizeDataAccessException`

### 問題 2: 為什麼會有多筆未完成記錄？

可能的原因：
1. **測試時多次進場但未離場**
2. **進場時的防重複檢查失效**（使用了舊的方法名稱）
3. **資料庫中有髒資料**

---

## ✅ 修復方案

### 1. 使用 Spring Data JPA 的 `findFirst` 方法

**修復前**:
```java
@Query("SELECT e FROM EntryLog e WHERE e.member.id = :memberId 
       AND e.facility = :facility AND e.exitTime IS NULL 
       ORDER BY e.entryTime DESC")
Optional<EntryLog> findUncompletedEntry(Long memberId, Facility facility);
```

**修復後**:
```java
// Spring Data JPA 自動只返回第一筆記錄
Optional<EntryLog> findFirstByMemberIdAndFacilityAndExitTimeIsNullOrderByEntryTimeDesc(
    Long memberId, 
    Facility facility
);
```

**優點**:
- Spring Data JPA 自動處理，確保只返回一筆
- 不需要手寫 `@Query`
- 更簡潔易讀

### 2. 更新 Service 層調用

**EntryLogServiceImpl.java**:

**進場檢查**:
```java
// 修復前
entryLogRepository.findUncompletedEntry(member.getId(), facility)
    .ifPresent(log -> {
        throw new BusinessException("您在此場域已有未完成的進場記錄，請先完成離場");
    });

// 修復後
entryLogRepository.findFirstByMemberIdAndFacilityAndExitTimeIsNullOrderByEntryTimeDesc(
    member.getId(), facility
).ifPresent(log -> {
    throw new BusinessException("您在此場域已有未完成的進場記錄，請先完成離場");
});
```

**離場處理**:
```java
// 修復前
EntryLog entryLog = entryLogRepository.findUncompletedEntry(member.getId(), facility)
    .orElseThrow(() -> new BusinessException("找不到對應的進場記錄"));

// 修復後
EntryLog entryLog = entryLogRepository
    .findFirstByMemberIdAndFacilityAndExitTimeIsNullOrderByEntryTimeDesc(
        member.getId(), facility
    )
    .orElseThrow(() -> new BusinessException("找不到對應的進場記錄"));
```

---

## 📋 修改清單

### 1. EntryLogRepository.java

**移除**:
```java
@Query("SELECT e FROM EntryLog e WHERE e.member.id = :memberId AND e.facility = :facility AND e.exitTime IS NULL ORDER BY e.entryTime DESC")
Optional<EntryLog> findUncompletedEntry(@Param("memberId") Long memberId, @Param("facility") Facility facility);
```

**新增**:
```java
Optional<EntryLog> findFirstByMemberIdAndFacilityAndExitTimeIsNullOrderByEntryTimeDesc(Long memberId, Facility facility);
```

**移除的 imports**:
- `org.springframework.data.jpa.repository.Query`
- `org.springframework.data.repository.query.Param`

### 2. EntryLogServiceImpl.java

**修改位置 1** - processEntry() 第 62 行:
```java
entryLogRepository.findFirstByMemberIdAndFacilityAndExitTimeIsNullOrderByEntryTimeDesc(...)
```

**修改位置 2** - processExit() 第 112 行:
```java
entryLogRepository.findFirstByMemberIdAndFacilityAndExitTimeIsNullOrderByEntryTimeDesc(...)
```

---

## 🧪 測試驗證

### 測試步驟

1. **清理資料庫髒資料**（可選）:
```sql
-- 檢查有多筆未完成記錄的會員
SELECT member_id, facility, COUNT(*) as count
FROM entry_log
WHERE exit_time IS NULL
GROUP BY member_id, facility
HAVING count > 1;

-- 手動完成舊的未完成記錄（設置 exit_time）
UPDATE entry_log 
SET exit_time = NOW(), 
    minutes = TIMESTAMPDIFF(MINUTE, entry_time, NOW())
WHERE exit_time IS NULL 
AND entry_time < NOW() - INTERVAL 1 DAY;
```

2. **重啟後端**

3. **測試進場**:
   - 掃描 QR Code 進場
   - 應該成功

4. **測試離場**:
   - 掃描 QR Code 離場
   - 應該成功，不再出現錯誤
   - 顯示使用時間和獲得點數

5. **測試重複進場**:
   - 不離場的情況下再次進場
   - 應該提示「已有未完成的進場記錄」

---

## 📊 Spring Data JPA 方法命名規則

### findFirst vs findTop

| 方法 | 說明 | 返回類型 |
|------|------|----------|
| `findFirstBy...` | 返回第一筆 | `Optional<T>` |
| `findTopBy...` | 返回第一筆（同 findFirst） | `Optional<T>` |
| `findBy...` | 返回所有符合的記錄 | `List<T>` |

### 方法命名解析

```java
findFirstByMemberIdAndFacilityAndExitTimeIsNullOrderByEntryTimeDesc
│    │    │       │  │        │  │        │     │    │        │
│    │    │       │  │        │  │        │     │    │        └─ Desc 降冪排序
│    │    │       │  │        │  │        │     │    └─ EntryTime 排序欄位
│    │    │       │  │        │  │        │     └─ OrderBy 排序關鍵字
│    │    │       │  │        │  │        └─ Null 條件
│    │    │       │  │        │  └─ Is 條件關鍵字
│    │    │       │  │        └─ ExitTime 欄位名
│    │    │       │  └─ And 邏輯運算子
│    │    │       └─ Facility 欄位名
│    │    └─ And 邏輯運算子
│    └─ MemberId 欄位名
└─ findFirst 只返回第一筆
```

---

## ⚠️ 重要提醒

### 資料完整性

如果資料庫中已經有多筆未完成記錄：
1. **方法 A（推薦）**: 修復資料
   ```sql
   UPDATE entry_log 
   SET exit_time = entry_time + INTERVAL 2 HOUR,
       minutes = 120
   WHERE exit_time IS NULL 
   AND id NOT IN (
       SELECT * FROM (
           SELECT MAX(id) 
           FROM entry_log 
           WHERE exit_time IS NULL 
           GROUP BY member_id, facility
       ) as t
   );
   ```

2. **方法 B**: 讓系統自動處理
   - `findFirst` 只會處理最新的一筆
   - 舊的記錄會被忽略（但仍在資料庫中）

### 預防措施

進場時的防重複檢查：
```java
// 已實現，確保不會重複進場
entryLogRepository.findFirstByMemberIdAndFacilityAndExitTimeIsNullOrderByEntryTimeDesc(...)
    .ifPresent(log -> {
        throw new BusinessException("您在此場域已有未完成的進場記錄，請先完成離場");
    });
```

---

## ✅ 完成檢查

- [x] 修改 EntryLogRepository 方法
- [x] 移除 `findUncompletedEntry()`
- [x] 添加 `findFirstBy...` 方法
- [x] 更新 EntryLogServiceImpl 兩處調用
- [x] 移除未使用的 imports
- [x] 編譯無錯誤

---

**出場功能錯誤已完全修復！請重啟後端並重新測試！** 🎉

