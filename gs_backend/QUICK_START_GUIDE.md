# 票券購買功能 - 快速啟動指南

## 🚀 5 分鐘快速測試

### 步驟 1: 啟動後端
```bash
cd /Users/demo0820/IdeaProjects/Gym_simple/gs_backend
# 確保 MySQL 正在運行
# 執行 Spring Boot 應用
```

### 步驟 2: 準備測試資料
確保資料庫中有：
- ✅ 測試會員（user@example.com）
- ✅ 點數帳戶（餘額 >= 100）
- ✅ 票券方案（ACTIVE 狀態）
- ✅ 回饋比率設定

### 步驟 3: 使用 Postman 測試

#### 3.1 登入取得 Token
```
POST http://localhost:8010/api/v1/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**複製回應中的 `accessToken`**

---

#### 3.2 創建訂單（不使用點數）
```
POST http://localhost:8010/api/v1/ticket-orders
Authorization: Bearer {YOUR_ACCESS_TOKEN}
Content-Type: application/json

{
  "ticketPlanId": 1,
  "pointRedeemed": 0
}
```

**預期**: 返回 `paymentUrl`（綠界表單）

---

#### 3.3 創建訂單（使用點數折抵）
```
POST http://localhost:8010/api/v1/ticket-orders
Authorization: Bearer {YOUR_ACCESS_TOKEN}
Content-Type: application/json

{
  "ticketPlanId": 1,
  "pointRedeemed": 50
}
```

**預期**: 
- `finalAmount` = `originPrice` - 50
- 點數帳戶扣除 50 點

---

#### 3.4 創建 0 元訂單
```
POST http://localhost:8010/api/v1/ticket-orders
Authorization: Bearer {YOUR_ACCESS_TOKEN}
Content-Type: application/json

{
  "ticketPlanId": 1,
  "pointRedeemed": 100
}
```

**預期**: 
- `finalAmount` = 0
- `paymentUrl` = "/api/v1/payments/confirm-zero/{orderId}"

**接著立即確認**:
```
POST http://localhost:8010/api/v1/payments/confirm-zero/{orderId}
Authorization: Bearer {YOUR_ACCESS_TOKEN}
```

**預期**: 訂單狀態變為 `PAID`，已購票券生成

---

#### 3.5 查詢我的訂單
```
GET http://localhost:8010/api/v1/ticket-orders/my-orders
Authorization: Bearer {YOUR_ACCESS_TOKEN}
```

**預期**: 返回訂單列表（分頁）

---

#### 3.6 取消訂單
```
POST http://localhost:8010/api/v1/ticket-orders/{orderId}/cancel
Authorization: Bearer {YOUR_ACCESS_TOKEN}
```

**預期**: 
- 訂單狀態變為 `CANCELLED`
- 折抵點數退還

---

### 步驟 4: 驗證資料庫

#### 檢查訂單
```sql
SELECT * FROM ticket_order WHERE member_id = 6;
```

#### 檢查已購票券
```sql
SELECT * FROM purchased_ticket WHERE member_id = 6;
```

#### 檢查點數異動
```sql
SELECT * FROM point_log WHERE point_account_id = (
  SELECT id FROM point_account WHERE member_id = 6
) ORDER BY created_time DESC;
```

---

## 🧪 進階測試

### 測試訂單過期自動取消

1. 創建一筆訂單
2. 在資料庫中修改 `expire_time`：
```sql
UPDATE ticket_order 
SET expire_time = DATE_SUB(NOW(), INTERVAL 1 MINUTE)
WHERE id = {orderId};
```
3. 等待 1 分鐘（排程器執行）
4. 檢查訂單狀態：
```sql
SELECT status FROM ticket_order WHERE id = {orderId};
-- 應為 'CANCELLED'
```

---

### 測試併發控制

使用 Postman Collection Runner：
1. 創建 10 個相同的訂單請求
2. 同時發送
3. 預期：只有 1 筆成功，其他 9 筆返回「重複待付款訂單」

---

## 📊 Console 日誌示例

### 創建訂單
```
🔨 buildToken - 開始生成 Token
👤 使用者: user@example.com
✅ Token 生成完成
```

### 0 元訂單確認
```
💰 處理 0 元訂單確認：訂單 #1
🎁 開始發放購買回饋點數：訂單 #1
✅ 購買回饋點數發放成功：+100.0 點
✅ 0 元訂單處理完成
```

### 訂單過期處理
```
⏰ 訂單排程器啟動：發現 1 筆過期訂單
🔄 處理過期訂單 #1
💰 退還點數：訂單 #1，金額：50
✅ 點數退還完成：+50 點
✅ 訂單 #1 已取消
✅ 訂單排程器完成：處理了 1 筆訂單
```

---

## ⚠️ 常見問題

### Q1: 訂單創建失敗，提示「方案不存在」
**檢查**: 
```sql
SELECT * FROM ticket_plan WHERE id = {ticketPlanId} AND status = 'ACTIVE';
```
確保方案存在且狀態為 ACTIVE

### Q2: 點數扣除失敗
**檢查**: 
```sql
SELECT * FROM point_account WHERE member_id = {memberId};
```
確保點數帳戶存在且餘額充足

### Q3: 0 元訂單確認失敗
**檢查**: 訂單的 `finalAmount` 是否真的為 0

### Q4: 排程器沒有執行
**檢查**: 
- `@EnableScheduling` 是否在 Application 類上
- Console 是否有「訂單排程器」相關日誌

---

## ✅ 測試完成檢查表

完成以下測試即可確認功能正常：

- [ ] 登入取得 Token
- [ ] 創建一般訂單（不折抵）
- [ ] 創建訂單（使用點數折抵）
- [ ] 創建 0 元訂單並確認
- [ ] 查詢訂單列表
- [ ] 查詢訂單詳情
- [ ] 取消訂單
- [ ] 驗證點數退還
- [ ] 驗證購買回饋發放
- [ ] 測試訂單過期自動取消
- [ ] 驗證所有錯誤情況

**全部通過 = 功能正常！** 🎉

---

**準備好了嗎？開始測試吧！** 🚀

