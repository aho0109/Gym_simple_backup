# 票券購買功能測試清單

## 📋 測試前準備

### 1. 資料庫準備
- [ ] 執行 `createScript.sql` 建立資料表
- [ ] 執行 `insertScript.sql` 插入測試資料
- [ ] 確認有測試用的票券方案（ACTIVE 狀態）
- [ ] 確認有測試用的回饋比率設定

### 2. 設定檢查
- [ ] `application.properties` 綠界設定正確
- [ ] 資料庫連線正常
- [ ] JWT 密鑰設定正確

---

## 🧪 功能測試項目

### 測試 1: 訂單創建 - 正常流程
**API**: `POST /api/v1/ticket-orders`

**請求範例**:
```json
{
  "ticketPlanId": 1,
  "pointRedeemed": 0
}
```

**預期結果**:
- ✅ 返回 200
- ✅ 回傳 `orderId`, `paymentUrl` 等資訊
- ✅ 訂單狀態為 `PENDING`
- ✅ 資料庫 `ticket_order` 表新增一筆記錄
- ✅ 資料庫 `payment` 表新增一筆記錄

---

### 測試 2: 訂單創建 - 使用點數折抵
**API**: `POST /api/v1/ticket-orders`

**前置條件**:
- 會員點數帳戶有足夠餘額（例如 100 點）

**請求範例**:
```json
{
  "ticketPlanId": 1,
  "pointRedeemed": 50
}
```

**預期結果**:
- ✅ 訂單 `finalAmount` = `originPrice` - 50
- ✅ 點數帳戶扣除 50 點
- ✅ `point_log` 新增一筆 `REDEEM` 記錄

---

### 測試 3: 訂單創建 - 純點數折抵（0元訂單）
**API**: `POST /api/v1/ticket-orders`

**前置條件**:
- 票券方案價格 = 100 元
- 會員點數 >= 100 點

**請求範例**:
```json
{
  "ticketPlanId": 1,
  "pointRedeemed": 100
}
```

**預期結果**:
- ✅ `finalAmount` = 0
- ✅ `paymentUrl` 指向 `/api/v1/payments/confirm-zero/{orderId}`
- ✅ Payment `method` = `POINT_ONLY`

---

### 測試 4: 訂單創建 - 錯誤處理

#### 4.1 點數不足
**請求**:
```json
{
  "ticketPlanId": 1,
  "pointRedeemed": 999999
}
```
**預期**: 返回 `點數餘額不足`

#### 4.2 折抵超過原價
**請求**:
```json
{
  "ticketPlanId": 1,
  "pointRedeemed": 999999
}
```
**預期**: 返回 `折抵點數不可超過商品原價`

#### 4.3 方案不存在
**請求**:
```json
{
  "ticketPlanId": 999999,
  "pointRedeemed": 0
}
```
**預期**: 返回 `票券方案不存在`

#### 4.4 已有有效票券
**前置條件**: 會員已有同場域的 ACTIVE 票券

**預期**: 返回 `您在健身房已有有效票券，無需重複購買`

#### 4.5 重複待付款訂單
**前置條件**: 會員已有同場域的 PENDING 訂單

**預期**: 返回 `您已有一筆待付款訂單，請勿重複操作`

---

### 測試 5: 0 元訂單確認
**API**: `POST /api/v1/payments/confirm-zero/{orderId}`

**前置條件**:
- 已創建一筆 `finalAmount = 0` 的訂單

**預期結果**:
- ✅ 訂單狀態更新為 `PAID`
- ✅ Payment 狀態更新為 `SUCCESS`
- ✅ `purchased_ticket` 新增一筆 ACTIVE 票券
- ✅ `point_log` 新增購買回饋記錄

---

### 測試 6: 綠界支付回調（模擬）
**API**: `POST /api/v1/payments/callback`

**請求範例**:
```
MerchantID=3002607
MerchantTradeNo=1T1735531234567
RtnCode=1
TradeDate=2025/12/30 14:30:00
TradeNo=ECPay123456789
CheckMacValue=<計算出的簽章>
```

**預期結果**:
- ✅ 簽章驗證通過
- ✅ 訂單狀態更新為 `PAID`
- ✅ Payment 記錄更新
- ✅ 生成已購票券
- ✅ 發放購買回饋點數

---

### 測試 7: 訂單查詢
**API**: `GET /api/v1/ticket-orders/my-orders`

**預期結果**:
- ✅ 返回會員的訂單列表（分頁）
- ✅ 按建立時間倒序排列

---

### 測試 8: 訂單詳情查詢
**API**: `GET /api/v1/ticket-orders/{orderId}`

**預期結果**:
- ✅ 返回訂單完整資訊
- ✅ 驗證所有權（只能查看自己的訂單）

---

### 測試 9: 訂單取消
**API**: `POST /api/v1/ticket-orders/{orderId}/cancel`

**前置條件**:
- 訂單狀態為 `PENDING`
- 訂單未過期

**預期結果**:
- ✅ 訂單狀態更新為 `CANCELLED`
- ✅ 如有折抵點數，退還至點數帳戶
- ✅ `point_log` 新增退還記錄

#### 9.1 錯誤處理 - 已付款訂單
**預期**: 返回 `只能取消待付款的訂單`

#### 9.2 錯誤處理 - 訂單過期
**預期**: 返回 `訂單已過期`

---

### 測試 10: 訂單過期自動取消（定時任務）
**排程**: 每分鐘執行

**測試步驟**:
1. 創建一筆訂單
2. 修改訂單的 `expire_time` 為過去時間
3. 等待 1 分鐘
4. 檢查訂單狀態

**預期結果**:
- ✅ 訂單自動更新為 `CANCELLED`
- ✅ 折抵點數自動退還
- ✅ Console 輸出處理日誌

---

## 🔍 資料庫驗證

### 訂單創建後檢查
```sql
-- 檢查訂單
SELECT * FROM ticket_order WHERE id = {orderId};

-- 檢查支付記錄
SELECT * FROM payment WHERE ticket_order_id = {orderId};

-- 檢查點數異動（如有折抵）
SELECT * FROM point_log WHERE related_ticket_order_id = {orderId};
```

### 支付成功後檢查
```sql
-- 檢查訂單狀態
SELECT status FROM ticket_order WHERE id = {orderId};
-- 應為 'PAID'

-- 檢查已購票券
SELECT * FROM purchased_ticket WHERE ticket_order_id = {orderId};
-- 應有一筆 ACTIVE 票券

-- 檢查購買回饋點數
SELECT * FROM point_log 
WHERE type = 'REWARD_PURCHASE' 
AND related_ticket_order_id = {orderId};
-- 應有一筆 COMPLETED 記錄
```

---

## 🐛 已知問題

### IDE 快取問題
`OrderScheduler` 中的 `findByStatusAndExpireTimeBefore` 顯示編譯錯誤，但實際上方法已定義。

**解決方法**:
1. File → Invalidate Caches and Restart
2. 或直接執行，實際運行無問題

---

## ✅ 測試完成檢查表

- [ ] 正常購買流程（需付款）
- [ ] 點數折抵購買
- [ ] 純點數折抵（0元）
- [ ] 所有錯誤情況
- [ ] 0元訂單確認
- [ ] 綠界回調處理（可選，需實際綠界環境）
- [ ] 訂單查詢
- [ ] 訂單取消
- [ ] 訂單過期自動取消
- [ ] 購買回饋點數發放
- [ ] 點數退還機制

---

## 📊 效能測試（可選）

### 併發測試
使用 JMeter 或 Postman Collection Runner：
- 同一會員同時創建多筆訂單
- 預期：只有一筆成功，其他返回 `重複待付款訂單`

### 負載測試
- 大量訂單創建請求
- 檢查資料庫鎖定情況
- 監控回應時間

---

**測試完成後，票券購買功能即可正式使用！** 🎉

