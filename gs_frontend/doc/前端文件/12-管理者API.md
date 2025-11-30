# 管理者 API

## 📋 API 清單總覽

### 票券方案管理（6 個）
| 方法 | 端點 | 說明 |
|------|------|------|
| POST | `/admin/ticket-plans` | 建立票券方案 |
| PUT | `/admin/ticket-plans/{planId}` | 更新票券方案 |
| POST | `/admin/ticket-plans/{planId}/activate` | 上架方案 |
| POST | `/admin/ticket-plans/{planId}/deactivate` | 下架方案 |
| GET | `/admin/ticket-plans` | 查詢所有方案（含下架） |
| DELETE | `/admin/ticket-plans/{planId}` | 刪除方案 |

### 回饋比率管理（5 個）
| 方法 | 端點 | 說明 |
|------|------|------|
| POST | `/admin/reward-rates` | 建立回饋比率 |
| PUT | `/admin/reward-rates/{rateId}` | 更新回饋比率 |
| GET | `/admin/reward-rates` | 查詢所有回饋比率（分頁） |
| GET | `/admin/reward-rates/list` | 查詢所有回饋比率（列表） |
| DELETE | `/admin/reward-rates/{rateId}` | 刪除回饋比率 |

### 會員管理（8 個）
| 方法 | 端點 | 說明 |
|------|------|------|
| GET | `/admin/members` | 查詢所有會員（分頁、搜尋） |
| GET | `/admin/members/{memberId}` | 查詢會員詳情 |
| PUT | `/admin/members/{memberId}/disable` | 停用會員 |
| PUT | `/admin/members/{memberId}/enable` | 啟用會員 |
| GET | `/admin/members/{memberId}/tickets` | 查詢會員票券 |
| GET | `/admin/members/{memberId}/entries` | 查詢會員進場記錄 |
| GET | `/admin/members/{memberId}/point-logs` | 查詢會員點數記錄 |
| GET | `/admin/members/{memberId}/orders` | 查詢會員訂單 |

---

## 🔐 權限說明

**所有管理者 API 都需要：**
- ✅ JWT Token 認證
- ✅ `ROLE_ADMIN` 角色權限

**請求 Header：**
```http
Authorization: Bearer {accessToken}
```

**權限不足回應（403）：**
```json
{
  "code": 403,
  "message": "權限不足，需要管理者權限",
  "data": null
}
```

---

## 📊 一、票券方案管理

### 1.1 建立票券方案

#### 請求

```http
POST /api/v1/admin/ticket-plans
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "title": "健身房月票",
  "facility": "GYM",
  "period": 30,
  "price": 1000,
  "rewardRateId": 1,
  "status": "ACTIVE"
}
```

#### 參數說明

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| title | string | ✅ | 方案名稱 |
| facility | string | ✅ | 場域類型（GYM/SWIM） |
| period | number | ✅ | 有效天數 |
| price | number | ✅ | 價格（元） |
| rewardRateId | number | ✅ | 回饋比率 ID |
| status | string | ✅ | 狀態（ACTIVE/INACTIVE） |

#### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": 1,
    "title": "健身房月票",
    "facility": "GYM",
    "period": 30,
    "price": 1000,
    "rewardRateId": 1,
    "status": "ACTIVE",
    "createdTime": "2025-12-01T10:00:00"
  }
}
```

---

### 1.2 更新票券方案

#### 請求

```http
PUT /api/v1/admin/ticket-plans/{planId}
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "title": "健身房月票（優惠）",
  "period": 30,
  "price": 900,
  "rewardRateId": 1
}
```

---

### 1.3 上架/下架方案

#### 上架

```http
POST /api/v1/admin/ticket-plans/{planId}/activate
```

#### 下架

```http
POST /api/v1/admin/ticket-plans/{planId}/deactivate
```

---

### 1.4 查詢所有方案（含下架）

```http
GET /api/v1/admin/ticket-plans?page=0&size=20
```

---

### 1.5 刪除方案

```http
DELETE /api/v1/admin/ticket-plans/{planId}
```

---

## 💰 二、回饋比率管理

### 2.1 建立回饋比率

#### 請求

```http
POST /api/v1/admin/reward-rates
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "facility": "GYM",
  "title": "健身房計時回饋",
  "pointsPerMinute": 0.2,
  "purchaseRewardRate": 0.1
}
```

#### 參數說明

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| facility | string | ✅ | 場域類型（GYM/SWIM） |
| title | string | ✅ | 比率名稱 |
| pointsPerMinute | number | ✅ | 每分鐘點數 |
| purchaseRewardRate | number | ✅ | 購票回饋比率（0.1 = 10%） |

---

### 2.2 更新回饋比率

```http
PUT /api/v1/admin/reward-rates/{rateId}
```

---

### 2.3 查詢所有回饋比率

```http
GET /api/v1/admin/reward-rates?page=0&size=20
GET /api/v1/admin/reward-rates/list
```

---

### 2.4 刪除回饋比率

```http
DELETE /api/v1/admin/reward-rates/{rateId}
```

---

## 👥 三、會員管理

### 3.1 查詢所有會員

#### 請求

```http
GET /api/v1/admin/members?keyword=張三&page=0&size=20
Authorization: Bearer {accessToken}
```

#### 查詢參數

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| keyword | string | ❌ | 搜尋關鍵字（姓名、Email、手機） |
| page | number | ❌ | 頁碼（預設 0） |
| size | number | ❌ | 每頁筆數（預設 20） |

---

### 3.2 查詢會員詳情

```http
GET /api/v1/admin/members/{memberId}
```

---

### 3.3 停用/啟用會員

```http
PUT /api/v1/admin/members/{memberId}/disable
PUT /api/v1/admin/members/{memberId}/enable
```

---

### 3.4 查詢會員票券

```http
GET /api/v1/admin/members/{memberId}/tickets
```

---

### 3.5 查詢會員進場記錄

```http
GET /api/v1/admin/members/{memberId}/entries?page=0&size=20
```

---

### 3.6 查詢會員點數記錄

```http
GET /api/v1/admin/members/{memberId}/point-logs?page=0&size=20
```

---

### 3.7 查詢會員訂單

```http
GET /api/v1/admin/members/{memberId}/orders?page=0&size=20
```

---

## ⚠️ 重要注意事項

### 1. 權限檢查

所有管理者 API 都需要：
- ✅ 有效的 JWT Token
- ✅ `ROLE_ADMIN` 角色

### 2. 敏感操作確認

以下操作建議二次確認：
- 刪除票券方案
- 刪除回饋比率
- 停用會員帳號

### 3. 資料驗證

建立/更新時的驗證：
- 價格必須大於 0
- 有效天數必須大於 0
- 回饋比率必須在 0-1 之間

---

**文檔版本：** v1.0  
**最後更新：** 2025-12-01

