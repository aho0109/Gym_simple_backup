# 票券購買 API 文檔

## 基礎資訊

- **Base URL**: `http://localhost:8010/api/v1`
- **認證方式**: Bearer Token (JWT)
- **Content-Type**: `application/json`

---

## API 列表

### 1. 創建訂單

**端點**: `POST /ticket-orders`

**需要認證**: ✅ 是

**請求 Body**:
```json
{
  "ticketPlanId": 1,       // 必填，票券方案 ID
  "pointRedeemed": 50      // 必填，折抵點數（0 表示不折抵）
}
```

**成功回應** (200):
```json
{
  "code": 200,
  "message": "success",
  "apiData": {
    "orderId": 1,
    "ticketPlanId": 1,
    "ticketPlanTitle": "健身房單月券",
    "facility": "GYM",
    "originPrice": 500,
    "pointRedeemed": 50,
    "finalAmount": 450,
    "pointReward": "100.0",
    "status": "PENDING",
    "createdTime": "2025-12-30T14:30:00",
    "expireTime": "2025-12-30T14:45:00",
    "paymentUrl": "<form id='ecpay-form' action='https://payment-stage.ecpay.com.tw/...' ...>"
  }
}
```

**錯誤回應**:
| 錯誤訊息 | 說明 |
|---------|------|
| 票券方案不存在 | ticketPlanId 無效 |
| 此方案已下架 | 方案狀態為 INACTIVE |
| 您在健身房已有有效票券，無需重複購買 | 已有相同場域的有效票券 |
| 點數餘額不足 | 點數不夠折抵 |
| 折抵點數不可超過商品原價 | pointRedeemed > originPrice |
| 您已有一筆待付款訂單，請勿重複操作 | 同場域已有 PENDING 訂單 |

**前端處理流程**:
```javascript
// 1. 發送創建訂單請求
const response = await axios.post('/api/v1/ticket-orders', {
  ticketPlanId: 1,
  pointRedeemed: 50
})

const { paymentUrl, finalAmount } = response.data.apiData

// 2. 判斷是否需要跳轉綠界
if (finalAmount > 0) {
  // 需要付款：將 paymentUrl (HTML Form) 插入 DOM 並自動提交
  document.body.innerHTML += paymentUrl
  // Form 會自動提交，跳轉到綠界
} else {
  // 0 元訂單：直接調用確認 API
  await axios.post(paymentUrl) // paymentUrl 會是 "/api/v1/payments/confirm-zero/{orderId}"
  // 跳轉到成功頁面
  router.push('/payment/success')
}
```

---

### 2. 確認 0 元訂單

**端點**: `POST /payments/confirm-zero/{orderId}`

**需要認證**: ✅ 是

**路徑參數**:
- `orderId`: 訂單 ID

**成功回應** (200):
```json
{
  "code": 200,
  "message": "success",
  "apiData": "Success"
}
```

**錯誤回應**:
| 錯誤訊息 | 說明 |
|---------|------|
| 非 0 元訂單，不可直接確認 | finalAmount > 0 |
| Order not found | 訂單不存在 |

---

### 3. 查詢我的訂單（分頁）

**端點**: `GET /ticket-orders/my-orders`

**需要認證**: ✅ 是

**查詢參數**:
- `page`: 頁碼（從 0 開始，預設 0）
- `size`: 每頁筆數（預設 20）
- `sort`: 排序欄位（預設 createdTime,desc）

**範例**: `/ticket-orders/my-orders?page=0&size=10`

**成功回應** (200):
```json
{
  "code": 200,
  "message": "success",
  "apiData": {
    "content": [
      {
        "orderId": 1,
        "ticketPlanId": 1,
        "ticketPlanTitle": "健身房單月券",
        "facility": "GYM",
        "originPrice": 500,
        "pointRedeemed": 50,
        "finalAmount": 450,
        "pointReward": "100.0",
        "status": "PAID",
        "createdTime": "2025-12-30T14:30:00",
        "expireTime": "2025-12-30T14:45:00",
        "paymentUrl": null
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 10
    },
    "totalElements": 1,
    "totalPages": 1
  }
}
```

---

### 4. 查詢我的訂單（全部）

**端點**: `GET /ticket-orders/my-orders/list`

**需要認證**: ✅ 是

**查詢參數**:
- `status`: 訂單狀態（可選，PENDING / PAID / CANCELLED / REFUNDED）

**範例**: 
- `/ticket-orders/my-orders/list` - 全部訂單
- `/ticket-orders/my-orders/list?status=PENDING` - 待付款訂單

**成功回應** (200):
```json
{
  "code": 200,
  "message": "success",
  "apiData": [
    {
      "orderId": 1,
      "ticketPlanId": 1,
      "ticketPlanTitle": "健身房單月券",
      "facility": "GYM",
      "originPrice": 500,
      "pointRedeemed": 50,
      "finalAmount": 450,
      "pointReward": "100.0",
      "status": "PAID",
      "createdTime": "2025-12-30T14:30:00",
      "expireTime": "2025-12-30T14:45:00",
      "paymentUrl": null
    }
  ]
}
```

---

### 5. 查詢訂單詳情

**端點**: `GET /ticket-orders/{orderId}`

**需要認證**: ✅ 是

**路徑參數**:
- `orderId`: 訂單 ID

**成功回應** (200):
```json
{
  "code": 200,
  "message": "success",
  "apiData": {
    "orderId": 1,
    "ticketPlanId": 1,
    "ticketPlanTitle": "健身房單月券",
    "facility": "GYM",
    "originPrice": 500,
    "pointRedeemed": 50,
    "finalAmount": 450,
    "pointReward": "100.0",
    "status": "PAID",
    "createdTime": "2025-12-30T14:30:00",
    "expireTime": "2025-12-30T14:45:00",
    "paymentUrl": null
  }
}
```

**錯誤回應**:
| 錯誤訊息 | 說明 |
|---------|------|
| 訂單不存在 | orderId 無效 |
| 無權操作此訂單 | 訂單不屬於當前會員 |

---

### 6. 取消訂單

**端點**: `POST /ticket-orders/{orderId}/cancel`

**需要認證**: ✅ 是

**路徑參數**:
- `orderId`: 訂單 ID

**成功回應** (200):
```json
{
  "code": 200,
  "message": "success",
  "apiData": "訂單已取消"
}
```

**錯誤回應**:
| 錯誤訊息 | 說明 |
|---------|------|
| 訂單不存在 | orderId 無效 |
| 無權操作此訂單 | 訂單不屬於當前會員 |
| 只能取消待付款的訂單 | 狀態不是 PENDING |
| 訂單已過期 | expireTime < 當前時間 |

---

## 訂單狀態說明

| 狀態 | 說明 | 可執行操作 |
|-----|------|-----------|
| PENDING | 待付款 | 取消訂單、完成付款 |
| PAID | 已付款 | 無（票券已生成） |
| CANCELLED | 已取消 | 無 |
| REFUNDED | 已退款 | 無 |

---

## 綠界支付流程

### 前端處理
```javascript
// 1. 創建訂單後，收到 paymentUrl (HTML Form)
const { paymentUrl } = response.data.apiData

// 2. 將 Form 插入 DOM
const formContainer = document.createElement('div')
formContainer.innerHTML = paymentUrl
document.body.appendChild(formContainer)

// 3. Form 會自動提交（內含 <script>document.getElementById('ecpay-form').submit();</script>）
// 4. 跳轉到綠界付款頁面
```

### 付款完成後
- 用戶完成付款 → 綠界回調後端 `/api/v1/payments/callback`
- 後端處理完成 → 綠界導回前端 `http://localhost:5174/payment/result`
- 前端顯示付款結果頁面

### 付款結果頁面建議實作
```vue
<!-- PaymentResult.vue -->
<template>
  <div>
    <h2>付款處理中...</h2>
    <p>正在確認您的付款狀態，請稍候</p>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

onMounted(async () => {
  // 等待 2 秒後查詢訂單狀態
  setTimeout(async () => {
    // 假設從 URL 參數獲取 orderId
    const orderId = new URLSearchParams(window.location.search).get('orderId')
    
    if (orderId) {
      const response = await axios.get(`/api/v1/ticket-orders/${orderId}`)
      
      if (response.data.apiData.status === 'PAID') {
        router.push('/payment/success')
      } else {
        router.push('/payment/failed')
      }
    }
  }, 2000)
})
</script>
```

---

## 錯誤處理統一格式

```json
{
  "code": 400,
  "message": "點數餘額不足",
  "apiData": null
}
```

**常見 HTTP 狀態碼**:
- `200` - 成功
- `400` - 請求參數錯誤
- `401` - 未認證（Token 無效或過期）
- `403` - 無權限
- `500` - 伺服器錯誤

---

## 測試用資料

### 測試會員
```
Email: user@example.com
Password: password123
```

### 測試票券方案
```sql
-- 查詢可用方案
SELECT id, title, price, facility, status 
FROM ticket_plan 
WHERE status = 'ACTIVE';
```

---

**API 文檔完成！準備好進行前端對接了！** 🚀

