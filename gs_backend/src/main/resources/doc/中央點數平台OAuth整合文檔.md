# 中央點數平台 OAuth 整合文檔

## 📅 文檔建立時間
**2025年12月1日**

---

## 🎯 整合目標

讓運動中心系統支援使用「中央點數平台」的帳號進行社交登入，類似 Google OAuth 的方式。使用者可以：
1. 使用中央點數平台帳號登入運動中心
2. 綁定中央點數平台帳號到現有運動中心帳號
3. 未來擴展：點數雙向匯入/匯出

---

## ✅ 已完成功能

### 1. 資料模型支援
- ✅ `UserOAuthBinding` 實體已支援多種 Provider
- ✅ 添加 `CENTRAL_POINT_SYSTEM` 到 Provider 枚舉
- ✅ 使用 `provider_id` 儲存中央平台的使用者 ID

### 2. OAuth 服務完整實作
**OAuthService 介面擴充**
- ✅ `handleCentralPointLogin(accessToken)` - 處理中央點數平台登入
- ✅ `bindCentralPointAccount(memberId, accessToken)` - 綁定帳號
- ✅ `unbindCentralPointAccount(memberId)` - 解綁帳號

**CentralPointService 新增**
- ✅ `verifyTokenAndGetUserInfo(accessToken)` - 驗證 Token 並取得使用者資訊
- ✅ `importPointsFromCentral(memberId, amount)` - 匯入點數（預留）
- ✅ `exportPointsToCentral(memberId, amount)` - 匯出點數（預留）

### 3. API 端點
| 方法 | 路徑 | 說明 | 權限 |
|------|------|------|------|
| POST | `/api/v1/oauth/central-point/login` | 中央點數平台登入 | 公開 |
| POST | `/api/v1/oauth/central-point/bind` | 綁定中央點數平台帳號 | 需登入 |
| POST | `/api/v1/oauth/central-point/unbind` | 解綁中央點數平台帳號 | 需登入 |

### 4. 配置設定
```properties
# 中央點數平台 OAuth 設定
oauth.central-point.api-url=http://localhost:9000
```

---

## 🔧 整合流程說明

### 登入流程

```
┌─────────────┐         ┌──────────────────┐         ┌──────────────┐
│   使用者     │         │  運動中心後端    │         │ 中央點數平台 │
└─────────────┘         └──────────────────┘         └──────────────┘
      │                          │                           │
      │  1. 登入中央點數平台     │                           │
      │─────────────────────────────────────────────────────>│
      │                          │                           │
      │  2. 取得 Access Token   │                           │
      │<─────────────────────────────────────────────────────│
      │                          │                           │
      │  3. POST /oauth/central-point/login                 │
      │  { accessToken: "..." } │                           │
      │─────────────────────────>│                           │
      │                          │                           │
      │                          │  4. 驗證 Token 並取得使用者資訊
      │                          │  GET /api/v1/oauth/user-info
      │                          │  Authorization: Bearer {token}
      │                          │───────────────────────────>│
      │                          │                           │
      │                          │  5. 回傳使用者資訊         │
      │                          │<───────────────────────────│
      │                          │                           │
      │                          │  6. 檢查是否已綁定          │
      │                          │     ├─ 已綁定 → 直接登入   │
      │                          │     └─ 未綁定 → 自動註冊   │
      │                          │                           │
      │  7. 回傳 JWT Token      │                           │
      │  (運動中心的 Token)      │                           │
      │<─────────────────────────│                           │
      │                          │                           │
      │  8. 使用運動中心服務     │                           │
      │─────────────────────────>│                           │
      │                          │                           │
```

### 綁定流程

```
1. 使用者先用傳統方式登入運動中心
2. 前端導向中央點數平台登入頁面
3. 取得中央點數平台的 Access Token
4. 呼叫綁定 API
   POST /api/v1/oauth/central-point/bind
   Authorization: Bearer {運動中心JWT}
   Body: { "idToken": "{中央平台AccessToken}" }
5. 後端驗證 Token 並建立綁定記錄
6. 綁定完成
```

---

## 📋 中央點數平台需要提供的 API

### 1. 使用者資訊 API (必須)
```
GET /api/v1/oauth/user-info
Authorization: Bearer {access_token}

Response:
{
  "userId": "central-user-123",
  "name": "張三",
  "email": "user@example.com",
  "phone": "0912345678",
  "centralPointBalance": 1000
}
```

### 2. 點數匯出 API (可選，未來擴展)
```
POST /api/v1/points/export
Authorization: Bearer {access_token}
Content-Type: application/json

Request:
{
  "targetSystem": "SPORTS_CENTER",
  "targetUserId": "運動中心會員ID",
  "amount": 100
}

Response:
{
  "success": true,
  "transactionId": "txn-123456",
  "remainingBalance": 900
}
```

### 3. 點數匯入 API (可選，未來擴展)
```
POST /api/v1/points/import
Authorization: Bearer {access_token}
Content-Type: application/json

Request:
{
  "sourceSystem": "SPORTS_CENTER",
  "sourceUserId": "運動中心會員ID",
  "amount": 50,
  "description": "從運動中心匯入"
}

Response:
{
  "success": true,
  "transactionId": "txn-123457",
  "newBalance": 950
}
```

---

## 🧪 測試範例

### 前端測試範例 (JavaScript)

```javascript
// 1. 使用中央點數平台登入（假設已取得 Access Token）
const centralPointToken = "central-point-access-token-xxx";

// 2. 呼叫運動中心的中央點數平台登入 API
fetch('http://localhost:8010/api/v1/oauth/central-point/login', {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json'
    },
    body: JSON.stringify({
        idToken: centralPointToken  // 這裡是中央點數平台的 Access Token
    })
})
.then(res => res.json())
.then(data => {
    if (data.code === 200) {
        // 儲存運動中心的 JWT Token
        localStorage.setItem('accessToken', data.apiData.accessToken);
        localStorage.setItem('refreshToken', data.apiData.refreshToken);
        console.log('登入成功！', data.apiData);
    } else {
        console.error('登入失敗：', data.message);
    }
});
```

### 綁定帳號範例

```javascript
// 1. 已登入運動中心
const sportsCenterToken = localStorage.getItem('accessToken');

// 2. 取得中央點數平台 Token
const centralPointToken = "central-point-access-token-xxx";

// 3. 呼叫綁定 API
fetch('http://localhost:8010/api/v1/oauth/central-point/bind', {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${sportsCenterToken}`
    },
    body: JSON.stringify({
        idToken: centralPointToken
    })
})
.then(res => res.json())
.then(data => {
    if (data.code === 200) {
        console.log('綁定成功！', data.apiData);
    } else {
        console.error('綁定失敗：', data.message);
    }
});
```

---

## 🔐 安全考量

### 1. Token 驗證
- ✅ 運動中心後端會向中央點數平台驗證 Access Token
- ✅ 不信任前端傳來的使用者資訊
- ✅ 必須從中央點數平台 API 取得使用者資訊

### 2. 綁定安全檢查
- ✅ 檢查中央平台帳號是否已被其他會員綁定
- ✅ 檢查會員是否已綁定中央平台帳號
- ✅ 解綁前檢查是否有設定密碼

### 3. API 安全
- 中央點數平台的 API 應該：
  - 使用 HTTPS
  - 驗證 Access Token 的有效性
  - 檢查 Token 是否過期
  - 實作 Rate Limiting

---

## 📊 資料庫結構

### user_oauth_binding 表
```sql
CREATE TABLE user_oauth_binding (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL,
    provider VARCHAR(20) NOT NULL,  -- 現在支援：GOOGLE, CENTRAL_POINT_SYSTEM
    provider_id VARCHAR(255) NOT NULL,  -- 中央平台的 userId
    provider_email VARCHAR(100),
    created_time DATETIME NOT NULL,
    updated_time DATETIME NOT NULL,
    UNIQUE KEY uk_provider_id (provider, provider_id),
    FOREIGN KEY (member_id) REFERENCES member(id)
);
```

### 範例資料
```sql
INSERT INTO user_oauth_binding 
(member_id, provider, provider_id, provider_email, created_time, updated_time)
VALUES 
(1, 'CENTRAL_POINT_SYSTEM', 'central-user-123', 'user@example.com', NOW(), NOW());
```

---

## ⚠️ 注意事項

### 1. 開發環境設定
```properties
# application.properties
oauth.central-point.api-url=http://localhost:9000

# 如果中央點數平台也在開發中，確保：
# 1. 中央點數平台啟動在 port 9000
# 2. CORS 設定允許運動中心的來源
# 3. API 端點正確實作
```

### 2. 生產環境設定
```properties
# application.properties (生產環境)
oauth.central-point.api-url=https://central-point-system.com

# 確保：
# 1. 使用 HTTPS
# 2. 正確的網域名稱
# 3. 防火牆規則允許通訊
```

### 3. 錯誤處理
```java
// 常見錯誤情況
- 中央點數平台 API 無法連接 → "無法連接中央點數平台，請稍後再試"
- Token 驗證失敗 → "中央點數平台 Token 驗證失敗"
- Email 已被註冊 → "此 Email 已被註冊，請使用帳號綁定功能"
- 已綁定其他帳號 → "此中央點數平台帳號已被其他會員綁定"
```

---

## 🚀 未來擴展功能

### 1. 點數雙向同步
```java
// 已預留介面
CentralPointService.importPointsFromCentral(memberId, amount);
CentralPointService.exportPointsToCentral(memberId, amount);

// 實作時需要：
// 1. 呼叫中央點數平台的點數 API
// 2. 建立點數異動記錄
// 3. 處理失敗回滾
```

### 2. SSO 單點登入
- 實作完整的 OAuth 2.0 Authorization Code Flow
- 支援 Refresh Token
- 實作登出通知

### 3. 更多整合
- 顯示中央點數平台的點數餘額
- 點數轉換匯率設定
- 點數轉移限額控制

---

## 📞 聯絡與支援

### 運動中心端
- API Base URL: `http://localhost:8010/api/v1`
- OAuth 端點: `/oauth/central-point/*`

### 中央點數平台端（需要實作）
- API Base URL: `http://localhost:9000/api/v1`
- 必須實作: `/oauth/user-info` (GET)
- 可選實作: `/points/export`, `/points/import` (POST)

---

## 🎯 完成度

| 功能 | 完成度 | 說明 |
|------|--------|------|
| 中央點數平台登入 | ✅ 100% | 完整實作 |
| 中央點數平台帳號綁定 | ✅ 100% | 完整實作 |
| 中央點數平台帳號解綁 | ✅ 100% | 完整實作 |
| API 端點 | ✅ 100% | 3 個端點完成 |
| 安全驗證 | ✅ 100% | 後端驗證完成 |
| 點數匯入 | ⏳ 50% | 介面預留，待中央平台 API 確定 |
| 點數匯出 | ⏳ 50% | 介面預留，待中央平台 API 確定 |

---

## 🎉 總結

**✅ 運動中心系統已完全支援中央點數平台 OAuth 登入！**

**整合方式與 Google OAuth 完全一致，只需：**
1. 中央點數平台實作使用者資訊 API
2. 前端取得中央點數平台的 Access Token
3. 呼叫運動中心的中央點數平台登入 API
4. 取得運動中心的 JWT Token
5. 開始使用運動中心的所有服務

**後續如需點數雙向同步，只需實作中央點數平台的點數 API 即可！**

---

**文檔建立時間：** 2025-12-01  
**作者：** GitHub Copilot  
**狀態：** ✅ 可投入使用

