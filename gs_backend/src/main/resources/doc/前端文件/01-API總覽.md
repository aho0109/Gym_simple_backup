# API 總覽

## 📋 所有 API 端點清單

**Base URL：** `http://localhost:8010/api/v1`

---

## 🔐 認證相關（公開）

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| POST | `/auth/register` | 註冊新會員 | 公開 |
| POST | `/auth/login` | 會員登入 | 公開 |
| POST | `/auth/refresh` | 刷新 Access Token | 公開 |
| POST | `/auth/logout` | 會員登出 | 需登入 |

---

## 🎭 OAuth 社交登入

### Google OAuth
| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| POST | `/oauth/google/login` | Google OAuth 登入 | 公開 |
| POST | `/oauth/google/bind` | 綁定 Google 帳號 | 需登入 |
| POST | `/oauth/google/unbind` | 解綁 Google 帳號 | 需登入 |

### 中央點數平台 OAuth
| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| POST | `/oauth/central-point/login` | 中央點數平台登入 | 公開 |
| POST | `/oauth/central-point/bind` | 綁定中央點數平台帳號 | 需登入 |
| POST | `/oauth/central-point/unbind` | 解綁中央點數平台帳號 | 需登入 |

---

## 👤 會員功能

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| GET | `/members/me` | 查詢個人資料 | 需登入 |

---

## 🎫 票券方案（使用者端）

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| GET | `/ticket-plans` | 查詢所有上架方案 | 公開 |
| GET | `/ticket-plans/facility/{facility}` | 查詢特定場域方案 | 公開 |
| GET | `/ticket-plans/{planId}` | 查詢方案詳情 | 公開 |

**場域類型：** `GYM`（健身房）、`SWIM`（游泳池）

---

## 🛒 訂單管理（使用者端）

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| POST | `/ticket-orders` | 建立訂單 | 需登入 |
| GET | `/ticket-orders/my-orders` | 我的訂單（分頁） | 需登入 |
| GET | `/ticket-orders/my-orders/list?status={status}` | 我的訂單（列表） | 需登入 |
| GET | `/ticket-orders/{orderId}` | 查詢訂單詳情 | 需登入 |
| POST | `/ticket-orders/{orderId}/cancel` | 取消訂單 | 需登入 |

**訂單狀態：** `PENDING`、`PAID`、`CANCELLED`

---

## 🎟️ 票券管理（使用者端）

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| GET | `/purchased-tickets/my-tickets` | 我的所有票券 | 需登入 |
| GET | `/purchased-tickets/my-tickets/{facility}?status={status}` | 查詢特定場域票券 | 需登入 |
| GET | `/purchased-tickets/{ticketId}` | 查詢票券詳情 | 需登入 |
| POST | `/purchased-tickets/{ticketId}/pause` | 暫停票券 | 需登入 |
| POST | `/purchased-tickets/{ticketId}/resume` | 恢復票券 | 需登入 |

**票券狀態：** `ACTIVE`、`INACTIVE`、`EXPIRED`、`USED_UP`

---

## 📱 QR Code 進出場

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| POST | `/qr/generate` | 產生 QR Code | 需登入 |
| POST | `/scanner/scan-entry` | 掃碼進場 | 掃描器 |
| POST | `/scanner/scan-exit` | 掃碼離場 | 掃描器 |

---

## 📋 進場記錄

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| GET | `/entry-logs/my-logs` | 我的進場記錄（分頁） | 需登入 |
| GET | `/entry-logs/my-logs/{facility}` | 特定場域進場記錄 | 需登入 |

---

## 💰 點數系統

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| GET | `/point-accounts/my-account` | 我的點數帳戶 | 需登入 |
| GET | `/point-logs/my-logs` | 點數異動記錄（分頁） | 需登入 |

---

## 🔧 管理者 - 票券方案管理

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| POST | `/admin/ticket-plans` | 建立票券方案 | 管理者 |
| PUT | `/admin/ticket-plans/{planId}` | 更新票券方案 | 管理者 |
| POST | `/admin/ticket-plans/{planId}/activate` | 上架方案 | 管理者 |
| POST | `/admin/ticket-plans/{planId}/deactivate` | 下架方案 | 管理者 |
| GET | `/admin/ticket-plans` | 查詢所有方案（含下架） | 管理者 |
| DELETE | `/admin/ticket-plans/{planId}` | 刪除方案 | 管理者 |

---

## 🔧 管理者 - 回饋比率管理

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| POST | `/admin/reward-rates` | 建立回饋比率 | 管理者 |
| PUT | `/admin/reward-rates/{rateId}` | 更新回饋比率 | 管理者 |
| GET | `/admin/reward-rates` | 查詢所有回饋比率（分頁） | 管理者 |
| GET | `/admin/reward-rates/list` | 查詢所有回饋比率（列表） | 管理者 |
| DELETE | `/admin/reward-rates/{rateId}` | 刪除回饋比率 | 管理者 |

---

## 🔧 管理者 - 會員管理

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| GET | `/admin/members?keyword={keyword}` | 查詢所有會員（分頁、搜尋） | 管理者 |
| GET | `/admin/members/{memberId}` | 查詢會員詳情 | 管理者 |
| PUT | `/admin/members/{memberId}/disable` | 停用會員 | 管理者 |
| PUT | `/admin/members/{memberId}/enable` | 啟用會員 | 管理者 |
| GET | `/admin/members/{memberId}/tickets` | 查詢會員票券 | 管理者 |
| GET | `/admin/members/{memberId}/entries` | 查詢會員進場記錄 | 管理者 |
| GET | `/admin/members/{memberId}/point-logs` | 查詢會員點數記錄 | 管理者 |

---

## 📊 統計資訊

**總計 API 端點：** 53 個

**分類統計：**
- 認證相關：4 個
- OAuth 登入：6 個
- 會員功能：1 個
- 票券方案：3 個
- 訂單管理：5 個
- 票券管理：5 個
- QR Code：3 個
- 進場記錄：2 個
- 點數系統：2 個
- 管理者功能：22 個

---

## 🔗 分頁參數說明

支援分頁的 API 可使用以下查詢參數：

| 參數 | 類型 | 說明 | 預設值 |
|------|------|------|--------|
| `page` | number | 頁碼（從 0 開始） | 0 |
| `size` | number | 每頁筆數 | 20 |
| `sort` | string | 排序欄位 | 依 API 而定 |

**範例：**
```
GET /api/v1/ticket-orders/my-orders?page=0&size=20&sort=createdTime,desc
```

---

## 📝 注意事項

1. **所有需登入的 API** 必須在 Header 中包含 JWT Token：
   ```
   Authorization: Bearer {accessToken}
   ```

2. **管理者 API** 需要 `ROLE_ADMIN` 權限

3. **時間格式** 統一使用 ISO 8601：
   ```
   2025-12-01T10:30:00
   ```

4. **日期格式** 統一使用：
   ```
   2025-12-01
   ```

5. **金額與點數** 使用整數或 BigDecimal

---

**文檔版本：** v1.0  
**最後更新：** 2025-12-01

