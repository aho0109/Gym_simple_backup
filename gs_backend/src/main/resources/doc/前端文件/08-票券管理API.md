# 票券管理 API

## 📋 API 清單

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| GET | `/purchased-tickets/my-tickets` | 我的所有票券 | 需登入 |
| GET | `/purchased-tickets/my-tickets/{facility}` | 查詢特定場域票券 | 需登入 |
| GET | `/purchased-tickets/{ticketId}` | 查詢票券詳情 | 需登入 |
| POST | `/purchased-tickets/{ticketId}/pause` | 暫停票券 | 需登入 |
| POST | `/purchased-tickets/{ticketId}/resume` | 恢復票券 | 需登入 |

---

## 1️⃣ 查詢我的所有票券

### 請求

```http
GET /api/v1/purchased-tickets/my-tickets
Authorization: Bearer {accessToken}
```

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": [
    {
      "id": 1,
      "ticketNo": "TKT20251201001",
      "ticketPlanTitle": "健身房月票",
      "facility": "GYM",
      "status": "ACTIVE",
      "activationDate": "2025-12-01",
      "expiryDate": "2025-12-31",
      "remainingDays": 30,
      "purchaseDate": "2025-12-01T10:00:00"
    },
    {
      "id": 2,
      "ticketNo": "TKT20251201002",
      "ticketPlanTitle": "游泳池月票",
      "facility": "SWIM",
      "status": "ACTIVE",
      "activationDate": "2025-12-01",
      "expiryDate": "2025-12-31",
      "remainingDays": 30,
      "purchaseDate": "2025-12-01T11:00:00"
    }
  ]
}
```

### 回應欄位說明

| 欄位 | 類型 | 說明 |
|------|------|------|
| id | number | 票券 ID |
| ticketNo | string | 票券編號 |
| ticketPlanTitle | string | 票券方案名稱 |
| facility | string | 場域類型（GYM/SWIM） |
| status | string | 票券狀態（ACTIVE/INACTIVE/EXPIRED/USED_UP） |
| activationDate | string | 啟用日期 |
| expiryDate | string | 到期日期 |
| remainingDays | number | 剩餘天數 |
| purchaseDate | string | 購買時間 |

### 票券狀態說明

| 狀態 | 說明 | 顯示建議 |
|------|------|---------|
| ACTIVE | 使用中 | 綠色 |
| INACTIVE | 已暫停 | 灰色 |
| EXPIRED | 已過期 | 紅色 |
| USED_UP | 已用完 | 橙色 |

---

## 2️⃣ 查詢特定場域票券

### 請求

```http
GET /api/v1/purchased-tickets/my-tickets/{facility}?status=ACTIVE
Authorization: Bearer {accessToken}
```

### 路徑參數

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| facility | string | ✅ | 場域類型（GYM 或 SWIM） |

### 查詢參數

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| status | string | ❌ | 票券狀態（ACTIVE/INACTIVE/EXPIRED/USED_UP） |

### 範例

**查詢所有健身房票券：**
```http
GET /api/v1/purchased-tickets/my-tickets/GYM
```

**查詢使用中的游泳池票券：**
```http
GET /api/v1/purchased-tickets/my-tickets/SWIM?status=ACTIVE
```

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": [
    {
      "id": 1,
      "ticketNo": "TKT20251201001",
      "ticketPlanTitle": "健身房月票",
      "facility": "GYM",
      "status": "ACTIVE",
      "activationDate": "2025-12-01",
      "expiryDate": "2025-12-31",
      "remainingDays": 30,
      "purchaseDate": "2025-12-01T10:00:00"
    }
  ]
}
```

### 錯誤回應

#### 400 - 無效的場域類型
```json
{
  "code": 400,
  "message": "無效的場域類型，只能是 GYM 或 SWIM",
  "data": null
}
```

---

## 3️⃣ 查詢票券詳情

### 請求

```http
GET /api/v1/purchased-tickets/{ticketId}
Authorization: Bearer {accessToken}
```

### 路徑參數

| 參數 | 類型 | 說明 |
|------|------|------|
| ticketId | number | 票券 ID |

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": 1,
    "ticketNo": "TKT20251201001",
    "ticketPlanTitle": "健身房月票",
    "facility": "GYM",
    "facilityName": "健身房",
    "status": "ACTIVE",
    "activationDate": "2025-12-01",
    "expiryDate": "2025-12-31",
    "remainingDays": 30,
    "totalPeriod": 30,
    "purchaseDate": "2025-12-01T10:00:00",
    "orderNo": "ORD20251201001",
    "originalPrice": 1000,
    "paidAmount": 950,
    "usageCount": 5,
    "lastEntryTime": "2025-12-01T15:30:00"
  }
}
```

### 詳細回應欄位說明

| 欄位 | 類型 | 說明 |
|------|------|------|
| id | number | 票券 ID |
| ticketNo | string | 票券編號 |
| ticketPlanTitle | string | 票券方案名稱 |
| facility | string | 場域類型代碼 |
| facilityName | string | 場域名稱 |
| status | string | 票券狀態 |
| activationDate | string | 啟用日期 |
| expiryDate | string | 到期日期 |
| remainingDays | number | 剩餘天數 |
| totalPeriod | number | 總有效天數 |
| purchaseDate | string | 購買時間 |
| orderNo | string | 訂單編號 |
| originalPrice | number | 原價 |
| paidAmount | number | 實付金額 |
| usageCount | number | 使用次數 |
| lastEntryTime | string | 最後進場時間（可能為 null） |

### 錯誤回應

#### 403 - 非票券所有者
```json
{
  "code": 403,
  "message": "無權訪問此票券",
  "data": null
}
```

#### 404 - 票券不存在
```json
{
  "code": 404,
  "message": "票券不存在",
  "data": null
}
```

---

## 4️⃣ 暫停票券

### 功能說明

暫停票券後：
- 票券狀態變更為 INACTIVE
- 暫停期間無法產生 QR Code 進場
- 到期日不會延長
- 可以隨時恢復

### 請求

```http
POST /api/v1/purchased-tickets/{ticketId}/pause
Authorization: Bearer {accessToken}
```

### 路徑參數

| 參數 | 類型 | 說明 |
|------|------|------|
| ticketId | number | 票券 ID |

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": "票券已暫停"
}
```

### 錯誤回應

#### 400 - 票券狀態不允許暫停
```json
{
  "code": 400,
  "message": "只能暫停 ACTIVE 狀態的票券",
  "data": null
}
```

#### 400 - 票券已過期
```json
{
  "code": 400,
  "message": "已過期的票券無法暫停",
  "data": null
}
```

#### 403 - 非票券所有者
```json
{
  "code": 403,
  "message": "無權操作此票券",
  "data": null
}
```

---

## 5️⃣ 恢復票券

### 功能說明

恢復票券後：
- 票券狀態從 INACTIVE 變更為 ACTIVE
- 可以正常產生 QR Code 進場
- 到期日不變

### 請求

```http
POST /api/v1/purchased-tickets/{ticketId}/resume
Authorization: Bearer {accessToken}
```

### 路徑參數

| 參數 | 類型 | 說明 |
|------|------|------|
| ticketId | number | 票券 ID |

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": "票券已恢復"
}
```

### 錯誤回應

#### 400 - 票券狀態不允許恢復
```json
{
  "code": 400,
  "message": "只能恢復 INACTIVE 狀態的票券",
  "data": null
}
```

#### 400 - 票券已過期
```json
{
  "code": 400,
  "message": "已過期的票券無法恢復",
  "data": null
}
```

#### 403 - 非票券所有者
```json
{
  "code": 403,
  "message": "無權操作此票券",
  "data": null
}
```

---

## 📊 票券狀態流程圖

```
購買完成 → ACTIVE (使用中)
              ↓
         ┌────┴────┐
         ↓         ↓
      暫停     到期/用完
         ↓         ↓
    INACTIVE   EXPIRED/USED_UP
         ↓
      恢復
         ↓
     ACTIVE
```

### 狀態轉換規則

| 當前狀態 | 可執行操作 | 目標狀態 | 說明 |
|---------|-----------|---------|------|
| ACTIVE | 暫停 | INACTIVE | 暫停使用 |
| ACTIVE | 自動 | EXPIRED | 到期日過期 |
| INACTIVE | 恢復 | ACTIVE | 恢復使用 |
| INACTIVE | 自動 | EXPIRED | 到期日過期 |
| EXPIRED | 無 | - | 已過期無法操作 |
| USED_UP | 無 | - | 已用完無法操作 |

---

## 🎯 使用場景

### 場景 1：查看所有票券
**用途：** 首頁或「我的票券」頁面  
**API：** `GET /purchased-tickets/my-tickets`  
**顯示：** 所有票券清單，按狀態分類

### 場景 2：進場前選擇票券
**用途：** 產生 QR Code 前選擇要使用的票券  
**API：** `GET /purchased-tickets/my-tickets/GYM?status=ACTIVE`  
**顯示：** 只顯示該場域可用的票券

### 場景 3：查看票券詳細資訊
**用途：** 票券詳情頁面  
**API：** `GET /purchased-tickets/{ticketId}`  
**顯示：** 完整的票券資訊、使用記錄

### 場景 4：暫時不使用票券
**用途：** 出國、受傷等需要暫停使用  
**API：** `POST /purchased-tickets/{ticketId}/pause`  
**注意：** 到期日不會延長

### 場景 5：恢復使用票券
**用途：** 暫停後要繼續使用  
**API：** `POST /purchased-tickets/{ticketId}/resume`  
**注意：** 需在到期日前恢復

---

## ⚠️ 重要注意事項

### 1. 票券有效期

- ✅ **啟用日期：** 訂單付款完成日
- ✅ **到期日期：** 啟用日期 + 方案有效天數
- ✅ **暫停不延長：** 暫停期間仍然計算在有效期內
- ⚠️ **建議：** 前端顯示剩餘天數和到期日期

**範例：**
```
購買 30 天票券
啟用日：2025-12-01
到期日：2025-12-31
暫停 5 天後恢復，到期日仍是 2025-12-31
```

### 2. 票券狀態檢查

產生 QR Code 前必須檢查：
- ✅ 狀態必須是 ACTIVE
- ✅ 未過期（`remainingDays > 0`）
- ✅ 場域匹配

### 3. 安全性

- ✅ 只能查詢/操作自己的票券
- ✅ 後端會驗證票券所有權
- ✅ 403 錯誤表示無權限

### 4. 自動過期機制

- ✅ 後端排程器每天凌晨檢查
- ✅ 超過到期日的票券自動變更為 EXPIRED
- ✅ 前端應同步更新狀態顯示

### 5. 顯示建議

**票券卡片應顯示：**
- 票券名稱
- 場域類型（圖示）
- 狀態徽章（顏色區分）
- 剩餘天數（醒目顯示）
- 到期日期
- 操作按鈕（暫停/恢復/查看詳情）

**狀態顏色建議：**
- ACTIVE → 綠色 (#28a745)
- INACTIVE → 灰色 (#6c757d)
- EXPIRED → 紅色 (#dc3545)
- USED_UP → 橙色 (#fd7e14)

---

## 🔔 即將到期提醒

### 建議實作

當 `remainingDays <= 7` 時，顯示提醒：

```json
{
  "type": "warning",
  "message": "您的健身房月票還有 3 天到期",
  "action": "立即續購"
}
```

### 判斷邏輯

```javascript
if (ticket.remainingDays <= 0) {
  // 已過期
  showExpiredBadge();
} else if (ticket.remainingDays <= 3) {
  // 緊急提醒（紅色）
  showUrgentWarning();
} else if (ticket.remainingDays <= 7) {
  // 一般提醒（黃色）
  showWarning();
}
```

---

## 📱 UI 互動建議

### 票券列表頁面

```
┌─────────────────────────────────┐
│ 我的票券                         │
├─────────────────────────────────┤
│ [全部] [使用中] [已暫停] [已過期]│
├─────────────────────────────────┤
│ ┌─────────────────────────────┐ │
│ │ 🏋️ 健身房月票        [使用中] │ │
│ │ 剩餘 25 天                   │ │
│ │ 到期：2025-12-31             │ │
│ │ [暫停] [查看詳情] [立即使用] │ │
│ └─────────────────────────────┘ │
│                                 │
│ ┌─────────────────────────────┐ │
│ │ 🏊 游泳池月票        [已暫停] │ │
│ │ 剩餘 20 天                   │ │
│ │ 到期：2025-12-26             │ │
│ │ [恢復] [查看詳情]            │ │
│ └─────────────────────────────┘ │
└─────────────────────────────────┘
```

### 票券詳情頁面

```
┌─────────────────────────────────┐
│ ← 返回   健身房月票              │
├─────────────────────────────────┤
│ 票券編號：TKT20251201001        │
│ 狀態：[使用中]                  │
│                                 │
│ 📅 有效期資訊                   │
│ • 啟用日期：2025-12-01          │
│ • 到期日期：2025-12-31          │
│ • 剩餘天數：25 天               │
│                                 │
│ 💰 購買資訊                     │
│ • 訂單編號：ORD20251201001      │
│ • 原價：NT$ 1,000               │
│ • 實付：NT$ 950                 │
│                                 │
│ 📊 使用記錄                     │
│ • 使用次數：5 次                │
│ • 最後進場：2025-12-01 15:30    │
│                                 │
│ [暫停票券] [查看進場記錄]       │
└─────────────────────────────────┘
```

---

## 🔄 與其他 API 的關聯

### 相關 API 流程

1. **購買票券：** `/ticket-orders` → 付款成功 → 自動產生票券
2. **產生 QR Code：** 需先查詢可用票券 → `/qr/generate`
3. **進場記錄：** `/entry-logs/my-logs` → 查看票券使用記錄
4. **點數系統：** 購票時獲得回饋點數

### 完整流程

```
建立訂單 → 付款完成 → 產生票券
           ↓
      查詢我的票券
           ↓
      選擇要使用的票券
           ↓
      產生 QR Code
           ↓
      掃描進場
           ↓
      掃描離場
           ↓
      查看進場記錄
```

---

## 📝 前端實作 Checklist

- [ ] 實作票券列表頁面（支援狀態篩選）
- [ ] 實作票券詳情頁面
- [ ] 實作暫停/恢復功能
- [ ] 顯示剩餘天數和到期日
- [ ] 即將到期提醒（7天內）
- [ ] 緊急到期提醒（3天內）
- [ ] 狀態徽章顏色區分
- [ ] 場域圖示區分
- [ ] 空狀態處理（無票券）
- [ ] 錯誤處理（403/404）
- [ ] Loading 狀態
- [ ] 下拉刷新
- [ ] 票券卡片點擊進入詳情
- [ ] 「立即使用」按鈕（導向 QR Code 頁面）

---

**文檔版本：** v1.0  
**最後更新：** 2025-12-01

