# 綠界支付返回問題修復報告

## 🐛 問題描述

付款成功後，綠界導回時出現 403 錯誤：
```
GET http://localhost:8010/your/order/result/page 403 (Forbidden)
```

## 🔍 原因分析

### 1. 重複的配置
`application.properties` 中有兩個 `client-back-url` 配置：
```properties
ecpay.client-back-url=http://localhost:5174/payment/result  # 正確的前端 URL
ecpay.client-back-url=http://localhost:8010/your/order/result/page  # 錯誤的後端 URL (覆蓋了前面的)
```

後面的配置覆蓋了前面的，導致綠界導回到不存在的後端路徑。

### 2. 缺少訂單 ID 參數
原本的 `ClientBackURL` 沒有包含訂單 ID，前端無法查詢訂單狀態。

## ✅ 修復方案

### 1. 移除重複配置
保留正確的前端 URL：
```properties
ecpay.client-back-url=http://localhost:5174/payment/result
```

### 2. 附加訂單 ID 參數
修改 `EcpayService.java`，在 ClientBackURL 中加入訂單 ID：
```java
params.put("ClientBackURL", ecpayProperties.getClientBackUrl() + "?orderId=" + order.getId());
```

## 🔄 完整流程

### 付款成功後的流程
```
1. 用戶在綠界完成付款
   ↓
2. 綠界發送 Server 端回調 (ReturnURL)
   → POST http://localhost:8010/api/v1/payments/callback
   → 後端處理：更新訂單、生成票券、發放點數
   ↓
3. 綠界導回用戶瀏覽器 (ClientBackURL)
   → GET http://localhost:5174/payment/result?orderId=123
   ↓
4. 前端支付結果頁面
   → 從 URL 獲取 orderId
   → 調用 GET /api/v1/ticket-orders/123 查詢訂單狀態
   → 顯示成功/失敗結果
```

## 📝 修改的檔案

### 1. application.properties
```diff
  ecpay.return-url=http://localhost:8010/api/v1/payments/callback
  ecpay.client-back-url=http://localhost:5174/payment/result
- ecpay.client-back-url=http://localhost:8010/your/order/result/page
```

### 2. EcpayService.java
```diff
  params.put("ReturnURL", ecpayProperties.getReturnUrl());
- params.put("ClientBackURL", ecpayProperties.getClientBackUrl());
+ params.put("ClientBackURL", ecpayProperties.getClientBackUrl() + "?orderId=" + order.getId());
```

## 🧪 測試步驟

### 1. 重啟後端
確保新的配置生效。

### 2. 創建訂單並付款
```
1. 訪問 http://localhost:5174/plans
2. 選擇方案購買（使用部分點數折抵，確保需要付款）
3. 在綠界測試環境完成付款
4. 觀察導回 URL
```

### 3. 驗證結果
**預期**:
- ✅ 導回到前端：`http://localhost:5174/payment/result?orderId=123`
- ✅ 前端顯示「處理中...」
- ✅ 2 秒後查詢訂單狀態
- ✅ 顯示「付款成功！」
- ✅ 可以跳轉到「我的票券」

## ⚠️ 注意事項

### ReturnURL vs ClientBackURL

| 參數 | 用途 | 接收者 | 時機 |
|------|------|--------|------|
| **ReturnURL** | Server 端回調 | 後端 API | 付款完成時，綠界 POST 通知 |
| **ClientBackURL** | 用戶導回 | 前端頁面 | 付款完成後，綠界 Redirect 用戶 |

- **ReturnURL**: 後端接收付款結果，更新訂單狀態
- **ClientBackURL**: 用戶看到的返回頁面

### 執行順序

實際上，綠界的執行順序可能是：
```
1. 用戶付款成功
2. 綠界 Redirect 用戶到 ClientBackURL (前端)
3. 綠界異步 POST 到 ReturnURL (後端)
```

所以前端可能需要等待 2-3 秒，確保後端回調處理完成。

## ✅ 修復完成

- [x] 移除重複的 client-back-url 配置
- [x] ClientBackURL 附加訂單 ID 參數
- [x] 確保前端可以從 URL 獲取 orderId
- [x] 前端支付結果頁面已實現查詢邏輯

**問題已解決！** 🎉

---

**修復時間**: 2025-12-30  
**影響範圍**: 綠界支付返回流程  
**風險等級**: 低（僅影響支付成功後的導回）

