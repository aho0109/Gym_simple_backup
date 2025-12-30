# OAuth 社交登入功能實作總結

## 📅 實作時間
**2025-12-01**

---

## ✅ 已完成功能

### Google OAuth 2.0 整合

#### 1. 核心功能
- ✅ Google OAuth 登入
  - 前端使用 Google Sign-In 取得 ID Token
  - 後端驗證 ID Token
  - 自動註冊新會員或直接登入
  - 發放 JWT Token
  
- ✅ Google 帳號綁定
  - 已登入會員可綁定 Google 帳號
  - 檢查 Google 帳號是否已被其他會員使用
  - 防止重複綁定
  
- ✅ Google 帳號解綁
  - 已綁定的會員可解綁 Google 帳號
  - 檢查是否有設定密碼（防止無法登入）

#### 2. 依賴新增
```xml
<!-- OAuth2 Client -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-client</artifactId>
</dependency>

<!-- Google API Client (for ID Token verification) -->
<dependency>
    <groupId>com.google.api-client</groupId>
    <artifactId>google-api-client</artifactId>
    <version>2.2.0</version>
</dependency>
```

#### 3. Service 層

**OAuthService 介面**
- `handleGoogleLogin(idToken)` - 處理 Google OAuth 登入
- `bindGoogleAccount(memberId, idToken)` - 綁定 Google 帳號
- `unbindGoogleAccount(memberId)` - 解綁 Google 帳號

**OAuthServiceImpl 實作**
```java
// 1. 驗證 Google ID Token
GoogleIdToken.Payload payload = verifyGoogleToken(idToken);

// 2. 查詢是否已有綁定記錄
UserOAuthBinding binding = oauthBindingRepository
    .findByProviderAndProviderId("GOOGLE", googleUserId)
    .orElse(null);

// 3a. 已綁定 → 直接登入
// 3b. 未綁定 → 自動註冊新會員
//    - 檢查 Email 是否已被使用
//    - 建立新會員（無密碼）
//    - 建立點數帳戶
//    - 建立 OAuth 綁定記錄

// 4. 產生 JWT Token
return authService.generateTokensForMember(member);
```

#### 4. Controller 層

**OAuthController** (`/api/v1/oauth`)
| 方法 | 路徑 | 說明 | 權限 |
|------|------|------|------|
| POST | `/google/login` | Google OAuth 登入 | 公開 |
| POST | `/google/bind` | 綁定 Google 帳號 | 需登入 |
| POST | `/google/unbind` | 解綁 Google 帳號 | 需登入 |

#### 5. Repository 擴充

**UserOAuthBindingRepository**
- `findByProviderAndProviderId(provider, providerId)` - 根據 provider 和 providerId 查詢
- `findByMemberAndProvider(member, provider)` - 根據會員和 provider 查詢

#### 6. AuthService 擴充
- ✅ `generateTokensForMember(member)` - 公開方法供 OAuth 使用

#### 7. SecurityConfig 更新
- ✅ 放行 `/api/v1/oauth/google/login`

#### 8. 配置設定
```properties
# Google OAuth 設定
oauth.google.client-id=YOUR_GOOGLE_CLIENT_ID.apps.googleusercontent.com
```

---

## 🔧 技術實作重點

### 1. Google ID Token 驗證
```java
GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
        new NetHttpTransport(), 
        GsonFactory.getDefaultInstance())
        .setAudience(Collections.singletonList(googleClientId))
        .build();

GoogleIdToken idToken = verifier.verify(idTokenString);
if (idToken != null) {
    return idToken.getPayload();
}
```

### 2. 自動註冊流程
```java
// OAuth 登入的會員沒有密碼
member.setPassword(null);

// 建立點數帳戶（與一般註冊相同）
PointAccount pointAccount = new PointAccount();
pointAccount.setMember(member);
pointAccount.setBalance(BigDecimal.ZERO);
pointAccountRepository.save(pointAccount);

// 建立 OAuth 綁定記錄
UserOAuthBinding binding = new UserOAuthBinding();
binding.setMember(member);
binding.setProvider(UserOAuthBinding.Provider.GOOGLE);
binding.setProviderId(googleUserId);
binding.setProviderEmail(email);
oauthBindingRepository.save(binding);
```

### 3. 綁定安全檢查
```java
// 1. 檢查此 Google 帳號是否已被其他會員綁定
oauthBindingRepository.findByProviderAndProviderId("GOOGLE", googleUserId)
        .ifPresent(existing -> {
            throw new BusinessException("此 Google 帳號已被其他會員綁定");
        });

// 2. 檢查此會員是否已綁定 Google 帳號
oauthBindingRepository.findByMemberAndProvider(member, UserOAuthBinding.Provider.GOOGLE)
        .ifPresent(existing -> {
            throw new BusinessException("此會員已綁定 Google 帳號，請先解綁");
        });
```

### 4. 解綁安全檢查
```java
// 檢查是否有設定密碼（如果沒有密碼且解綁，會無法登入）
if (member.getPassword() == null || member.getPassword().isEmpty()) {
    throw new BusinessException("請先設定密碼後再解綁 Google 帳號");
}
```

---

## 🧪 使用流程

### 方式一：Google OAuth 登入（新會員）

1. **前端整合 Google Sign-In**
```html
<!-- Google Sign-In SDK -->
<script src="https://accounts.google.com/gsi/client" async defer></script>

<script>
function handleCredentialResponse(response) {
    const idToken = response.credential;
    
    // 呼叫後端 API
    fetch('http://localhost:8010/api/v1/oauth/google/login', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ idToken: idToken })
    })
    .then(res => res.json())
    .then(data => {
        // 儲存 JWT Token
        localStorage.setItem('accessToken', data.apiData.accessToken);
        localStorage.setItem('refreshToken', data.apiData.refreshToken);
        
        console.log('登入成功！', data.apiData);
    });
}

window.onload = function () {
    google.accounts.id.initialize({
        client_id: "YOUR_GOOGLE_CLIENT_ID.apps.googleusercontent.com",
        callback: handleCredentialResponse
    });
    
    google.accounts.id.renderButton(
        document.getElementById("buttonDiv"),
        { theme: "outline", size: "large" }
    );
};
</script>

<div id="buttonDiv"></div>
```

2. **後端處理**
```
POST /api/v1/oauth/google/login
{
  "idToken": "eyJhbGciOiJSUzI1NiIsImtpZCI6..."
}

Response:
{
  "code": 200,
  "message": "Success",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6...",
    "refreshToken": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "memberId": 123,
    "name": "張三",
    "role": "ROLE_USER"
  }
}
```

### 方式二：綁定 Google 帳號（現有會員）

1. **會員先登入（傳統方式）**
2. **前端取得 Google ID Token**
3. **呼叫綁定 API**
```
POST /api/v1/oauth/google/bind
Authorization: Bearer <JWT_TOKEN>
{
  "idToken": "eyJhbGciOiJSUzI1NiIsImtpZCI6..."
}

Response:
{
  "code": 200,
  "message": "Success",
  "data": "Google 帳號綁定成功"
}
```

### 方式三：解綁 Google 帳號

```
POST /api/v1/oauth/google/unbind
Authorization: Bearer <JWT_TOKEN>

Response:
{
  "code": 200,
  "message": "Success",
  "data": "Google 帳號解綁成功"
}
```

---

## 📋 Google Cloud Console 設定步驟

### 1. 建立專案
1. 前往 [Google Cloud Console](https://console.cloud.google.com/)
2. 建立新專案或選擇現有專案

### 2. 啟用 Google+ API
1. 前往「API 和服務」→「程式庫」
2. 搜尋「Google+ API」
3. 點擊「啟用」

### 3. 建立 OAuth 2.0 憑證
1. 前往「API 和服務」→「憑證」
2. 點擊「建立憑證」→「OAuth 用戶端 ID」
3. 應用程式類型選擇「網頁應用程式」
4. 設定「已授權的 JavaScript 來源」
   - `http://localhost:3000`（前端開發）
   - `http://localhost:5173`（Vite）
   - `https://your-domain.com`（正式環境）
5. 設定「已授權的重新導向 URI」（選填）
6. 建立後複製「用戶端 ID」

### 4. 更新 application.properties
```properties
oauth.google.client-id=YOUR_GOOGLE_CLIENT_ID.apps.googleusercontent.com
```

---

## ⚠️ 注意事項

### 1. OAuth 登入的會員特性
- 沒有密碼（`password = null`）
- 可以綁定傳統登入（設定密碼）
- 解綁前必須先設定密碼

### 2. Email 衝突處理
如果 Google 帳號的 Email 已被傳統註冊使用：
```
錯誤訊息：此 Email 已被註冊，請使用帳號綁定功能
```
解決方法：
1. 使用傳統方式登入
2. 呼叫綁定 API

### 3. 安全性考量
- ID Token 必須在後端驗證（不能信任前端）
- 使用 Google API Client 驗證 Token 簽名
- 檢查 Token 的 audience（client_id）
- 檢查 Token 是否過期

### 4. 生產環境設定
```properties
# 正式環境使用正確的 Client ID
oauth.google.client-id=YOUR_PROD_CLIENT_ID.apps.googleusercontent.com

# 前端來源必須在 Google Console 設定中
# 已授權的 JavaScript 來源：
# - https://your-domain.com
```

---

## 🚀 未來擴展建議

### 1. LINE OAuth 整合
```java
public interface OAuthService {
    // Google
    AuthResult handleGoogleLogin(String idToken);
    
    // LINE（未來）
    AuthResult handleLineLogin(String code);
    void bindLineAccount(Long memberId, String code);
    void unbindLineAccount(Long memberId);
}
```

### 2. Facebook OAuth 整合
類似 Google 的實作流程

### 3. Apple Sign In
iOS/macOS 應用必備

### 4. 多重綁定
一個會員可以同時綁定 Google、LINE、Facebook

---

## 📊 資料庫結構

### user_oauth_binding 表
```sql
CREATE TABLE user_oauth_binding (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL,
    provider VARCHAR(20) NOT NULL,  -- GOOGLE, LINE, FACEBOOK
    provider_id VARCHAR(255) NOT NULL,
    provider_email VARCHAR(100),
    created_time DATETIME NOT NULL,
    updated_time DATETIME NOT NULL,
    UNIQUE KEY uk_provider_id (provider, provider_id),
    FOREIGN KEY (member_id) REFERENCES member(id)
);
```

---

## 🎯 完成度統計

| 功能 | 完成度 | 說明 |
|------|--------|------|
| Google OAuth 登入 | ✅ 100% | 完整實作 |
| Google 帳號綁定 | ✅ 100% | 完整實作 |
| Google 帳號解綁 | ✅ 100% | 完整實作 |
| LINE OAuth | ⏳ 0% | 未實作 |
| Facebook OAuth | ⏳ 0% | 未實作 |
| Apple Sign In | ⏳ 0% | 未實作 |

**Google OAuth 完成度：100%** ✅

---

## 🏆 技術亮點

1. ✅ Google ID Token 後端驗證
2. ✅ 自動註冊新會員
3. ✅ 完整的安全檢查（綁定/解綁）
4. ✅ 防止 Email 衝突
5. ✅ 防止解綁後無法登入
6. ✅ 統一的 JWT Token 機制
7. ✅ 支援傳統登入與 OAuth 登入共存

---

**實作完成時間：** 2025-12-01  
**實作者：** GitHub Copilot  
**功能狀態：** ✅ 可投入使用（需配置 Google Client ID）

