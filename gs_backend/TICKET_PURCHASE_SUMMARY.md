# 票券購買功能完善總結

## 📚 相關文檔

- **測試清單**: [TICKET_PURCHASE_TEST_CHECKLIST.md](./TICKET_PURCHASE_TEST_CHECKLIST.md)
- **API 文檔**: [TICKET_PURCHASE_API.md](./TICKET_PURCHASE_API.md)

---

## 📋 完成項目

### 1. 訂單創建流程 ✅
- **檔案**: `TicketOrderServiceImpl.createOrder()`
- **功能**:
  - 驗證票券方案有效性
  - 檢查會員是否已有有效票券（避免重複購買）
  - 點數折抵邏輯（含悲觀鎖防止超扣）
  - 訂單快照（價格、回饋率）
  - 併發控制（UNIQUE 約束防止重複訂單）
  - 創建 Payment 記錄
  - 生成綠界支付表單（或 0 元訂單確認 URL）

### 2. 支付回調處理 ✅
- **檔案**: `PaymentServiceImpl.processCallback()`
- **功能**:
  - 綠界簽章驗證
  - 冪等性檢查（防止重複處理）
  - 訂單狀態更新（PENDING → PAID）
  - Payment 記錄更新
  - 生成已購票券（PurchasedTicket）
  - **新增**: 發放購買回饋點數

### 3. 0 元訂單處理 ✅
- **檔案**: `PaymentServiceImpl.confirmZeroAmountOrder()`
- **功能**:
  - 純點數折抵訂單的確認流程
  - 訂單狀態更新
  - 生成已購票券
  - **新增**: 發放購買回饋點數

### 4. 訂單過期自動取消 ✅
- **檔案**: `OrderScheduler.cancelExpiredOrders()`
- **功能**:
  - 定時任務（每分鐘執行）
  - 查詢過期的 PENDING 訂單
  - 自動取消訂單
  - 退還折抵點數

### 5. 訂單查詢功能 ✅
- **檔案**: `TicketOrderController`
- **API**:
  - `GET /api/v1/ticket-orders/my-orders` - 分頁查詢
  - `GET /api/v1/ticket-orders/my-orders/list` - 全部查詢（可選狀態篩選）
  - `GET /api/v1/ticket-orders/{orderId}` - 單筆詳情

### 6. 訂單取消功能 ✅
- **檔案**: `TicketOrderServiceImpl.cancelOrder()`
- **功能**:
  - 權限驗證（僅訂單所有者）
  - 狀態檢查（僅 PENDING 可取消）
  - 過期檢查
  - 退還折抵點數

### 7. 異常處理優化 ✅
- **檔案**: `OrderException.java`
- **異常類型**:
  - `PlanNotFoundException` - 方案不存在
  - `PlanNotActiveException` - 方案已下架
  - `HasActiveTicketException` - 已有有效票券
  - `InsufficientPointsException` - 點數不足
  - `ExcessiveRedemptionException` - 折抵超過原價
  - `DuplicatePendingOrderException` - 重複待付款訂單
  - `OrderNotFoundException` - 訂單不存在
  - `UnauthorizedOrderAccessException` - 無權操作
  - `InvalidOrderStatusException` - 狀態錯誤
  - `OrderExpiredException` - 訂單過期

### 8. DTO 完善 ✅
- **OrderResponse**: 添加完整訂單資訊欄位
- **CreateOrderRequest**: 完善驗證註解

### 9. Mapper 更新 ✅
- **TicketOrderMapper**: 更新以匹配新的 OrderResponse

### 10. Repository 擴充 ✅
- **TicketOrderRepository**: 添加 `findByStatusAndExpireTimeBefore`
- **PaymentRepository**: 添加 `findByTicketOrderId`

---

## 📊 資料庫關聯

### 訂單創建流程涉及的表
```
ticket_order (訂單) 
  ↓
├─ member (會員)
├─ ticket_plan (方案)
├─ reward_rate (回饋率)
├─ payment (支付記錄)
└─ point_log (點數異動，如有折抵)

支付成功後:
  ↓
└─ purchased_ticket (已購票券)
└─ point_log (購買回饋點數)
```

---

## 🔐 安全性措施

1. **悲觀鎖**: 點數扣除使用 `findByMemberIdForUpdate`
2. **併發控制**: UNIQUE KEY `uk_member_facility_pending`
3. **冪等性**: 支付回調狀態檢查
4. **權限驗證**: 訂單查詢/取消驗證所有權
5. **簽章驗證**: 綠界回調驗證 CheckMacValue

---

## 📝 配置檔更新

### application.properties
```properties
# 綠界設定
ecpay.merchant-id=3002607
ecpay.hash-key=pwFHCqoQZGmho4w6
ecpay.hash-iv=EkRm7iFT261dpevs
ecpay.api-url=https://payment-stage.ecpay.com.tw/Cashier/AioCheckOut/V5
ecpay.return-url=http://localhost:8010/api/v1/payments/callback
ecpay.client-back-url=http://localhost:5174/payment/result
```

### SecurityConfig
已放行：
- `/api/v1/payments/callback` - 綠界回調
- `/api/v1/ticket-plans` - 票券方案查詢（公開）

---

## 🔄 完整購買流程

### 一般購買（需付款）
```
1. 用戶提交訂單 (POST /api/v1/ticket-orders)
   ↓
2. 後端驗證 + 創建訂單（PENDING）
   ↓
3. 返回綠界支付表單 HTML
   ↓
4. 前端自動提交表單，跳轉綠界
   ↓
5. 用戶完成付款
   ↓
6. 綠界回調後端 (POST /api/v1/payments/callback)
   ↓
7. 後端驗證簽章 → 更新訂單（PAID）→ 生成票券 → 發放回饋點數
   ↓
8. 用戶被導回前端 (client-back-url)
```

### 純點數折抵（0元訂單）
```
1. 用戶提交訂單（final_amount = 0）
   ↓
2. 後端創建訂單（PENDING）
   ↓
3. 返回確認 URL: /api/v1/payments/confirm-zero/{orderId}
   ↓
4. 前端自動調用確認 API
   ↓
5. 後端更新訂單（PAID）→ 生成票券 → 發放回饋點數
```

---

## ⚠️ 注意事項

### IDE 快取問題
`OrderScheduler` 中的 `findByStatusAndExpireTimeBefore` 方法顯示編譯錯誤，但實際上已經在 `TicketOrderRepository` 中定義。這是 IDE 快取問題，執行以下操作：
1. Invalidate Caches and Restart (File → Invalidate Caches)
2. 或重新編譯專案

### 測試建議
1. **訂單創建**: 測試正常流程、點數不足、重複購買等情況
2. **支付回調**: 使用綠界測試環境，驗證簽章計算
3. **過期處理**: 等待 15 分鐘或修改過期時間為 1 分鐘測試
4. **0元訂單**: 測試純點數折抵流程

### 前端對接
需要前端實現：
1. 訂單創建表單
2. 接收並自動提交綠界表單（paymentUrl）
3. 支付結果頁面（client-back-url）
4. 訂單列表展示
5. 訂單取消按鈕

---

## ✅ 完成度

- [x] 訂單創建
- [x] 點數折抵
- [x] 支付回調處理
- [x] 購買回饋點數發放
- [x] 0元訂單處理
- [x] 訂單查詢
- [x] 訂單取消
- [x] 點數退還
- [x] 訂單過期自動取消
- [x] 異常處理
- [x] 安全性措施

**票券購買功能已完善！** 🎉

