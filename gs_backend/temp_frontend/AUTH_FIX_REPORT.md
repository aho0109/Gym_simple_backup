# 🔧 前端認證機制修復報告

**修復日期：** 2025-12-01  
**狀態：** ✅ 已修復

---

## 🐛 發現的問題

### 1. Token 存儲機制錯誤 ❌
**問題：**
- Refresh Token 存在 localStorage（不安全）
- Refresh Token 也存在 Cookie（重複）
- Access Token 和 Refresh Token 都在前端可見

**後端設計：**
- ✅ Refresh Token：只存 HttpOnly Cookie（安全）
- ✅ Access Token：存 localStorage（前端需要）

### 2. Cookie 支援未啟用 ❌
**問題：** Axios 未啟用 `withCredentials`，導致 Cookie 無法傳送

### 3. Token 刷新邏輯錯誤 ❌
**問題：** 前端嘗試從 localStorage 讀取 refreshToken 並傳給後端

### 4. 登出邏輯錯誤 ❌
**問題：** 登出時傳送 localStorage 中的 refreshToken

---

## ✅ 修復內容

### 1. stores/auth.js

#### State 修正
```javascript
// 修復前 ❌
const refreshToken = ref(localStorage.getItem('refreshToken') || '')

// 修復後 ✅
// 移除 refreshToken，因為它在 HttpOnly Cookie 中
```

#### 登入修正
```javascript
// 修復前 ❌
localStorage.setItem('refreshToken', newRefreshToken)

// 修復後 ✅
// 只保存 accessToken 和 user 資訊
localStorage.setItem('accessToken', newAccessToken)
localStorage.setItem('user', JSON.stringify({ memberId, name, role }))
```

#### 登出修正
```javascript
// 修復前 ❌
await logoutApi({ refreshToken: refreshToken.value })

// 修復後 ✅
await logoutApi({}) // 後端從 Cookie 讀取
```

#### 初始化載入使用者資訊
```javascript
// 新增 ✅
const savedUser = localStorage.getItem('user')
if (savedUser) {
  user.value = JSON.parse(savedUser)
}
```

---

### 2. utils/request.js

#### 啟用 Cookie 支援
```javascript
// 修復前 ❌
const api = axios.create({
  baseURL: '/api/v1',
  timeout: 10000
})

// 修復後 ✅
const api = axios.create({
  baseURL: '/api/v1',
  timeout: 10000,
  withCredentials: true // 啟用 Cookie
})
```

#### Token 刷新邏輯
```javascript
// 修復前 ❌
const refreshToken = localStorage.getItem('refreshToken')
const response = await axios.post('/api/v1/auth/refresh', {
  refreshToken
})

// 修復後 ✅
const response = await axios.post('/api/v1/auth/refresh', {}, {
  withCredentials: true // 後端從 Cookie 讀取
})
```

---

### 3. api/auth.js

#### 登出 API
```javascript
// 修復前 ❌
export function logout(data) {
  return api.post('/auth/logout', data)
}

// 修復後 ✅
export function logout() {
  return api.post('/auth/logout', {})
}
```

#### 刷新 Token API
```javascript
// 修復前 ❌
export function refreshToken(data) {
  return api.post('/auth/refresh', data)
}

// 修復後 ✅
export function refreshToken() {
  return api.post('/auth/refresh', {})
}
```

---

## 🎯 修復後的機制

### Token 流程

```
┌─────────────┐
│   登入請求   │
└──────┬──────┘
       │
       ▼
┌─────────────────────────────────┐
│        後端回應                  │
│  - accessToken (JSON)           │
│  - refreshToken (Set-Cookie)    │
└──────┬──────────────────────────┘
       │
       ▼
┌─────────────────────────────────┐
│        前端處理                  │
│  - accessToken → localStorage   │
│  - user 資訊 → localStorage     │
│  - refreshToken → Cookie (自動)  │
└─────────────────────────────────┘
```

### API 請求流程

```
┌──────────────┐
│  API 請求    │
└──────┬───────┘
       │
       ▼
┌─────────────────────────────┐
│  自動添加                    │
│  - Authorization Header     │
│  - Cookie (withCredentials) │
└──────┬──────────────────────┘
       │
       ▼ 401?
┌─────────────────────────────┐
│  Token 刷新                  │
│  - POST /auth/refresh       │
│  - withCredentials: true    │
│  - Cookie 自動帶上          │
└──────┬──────────────────────┘
       │
       ▼
┌─────────────────────────────┐
│  更新 accessToken           │
│  - localStorage             │
│  - 重試原請求               │
└─────────────────────────────┘
```

---

## 🧪 驗證方法

### 1. 檢查 localStorage
登入後，localStorage 應該只有：
```javascript
{
  "accessToken": "eyJhbGc...",
  "user": "{\"memberId\":1,\"name\":\"測試\",\"role\":\"ROLE_USER\"}"
}
```

❌ **不應該有** `refreshToken`

### 2. 檢查 Cookie
登入後，Cookie 中應該有：
```
refreshToken=eyJhbGc...; HttpOnly; Secure; SameSite=Strict
```

### 3. 檢查網路請求
所有 API 請求的 Header 應該包含：
```
Authorization: Bearer eyJhbGc...
Cookie: refreshToken=eyJhbGc...
```

### 4. 測試 Token 刷新
1. 等待 accessToken 過期（或手動刪除）
2. 發送任何 API 請求
3. 應該自動刷新並重試
4. localStorage 中的 accessToken 會更新

### 5. 測試登出
1. 點擊登出
2. localStorage 清空
3. Cookie 中的 refreshToken 被清除（後端處理）
4. 導向登入頁

---

## 📋 修改文件清單

| 文件 | 修改內容 | 狀態 |
|------|---------|------|
| stores/auth.js | 移除 refreshToken，修正登入/登出/初始化 | ✅ |
| utils/request.js | 啟用 withCredentials，修正刷新邏輯 | ✅ |
| api/auth.js | 修正 logout 和 refreshToken API | ✅ |

---

## 🚀 下一步

### 測試步驟

1. **清除舊數據**
```javascript
// 在瀏覽器 Console 執行
localStorage.clear()
```

2. **重新登入**
- 訪問登入頁面
- 輸入帳號密碼
- 登入成功

3. **檢查存儲**
```javascript
// localStorage 應該只有這兩個
console.log(localStorage.getItem('accessToken'))
console.log(localStorage.getItem('user'))

// 不應該有 refreshToken
console.log(localStorage.getItem('refreshToken')) // null
```

4. **檢查 Cookie**
- 打開 DevTools → Application → Cookies
- 應該看到 `refreshToken` (HttpOnly)

5. **測試頁面**
- 訪問「我的點數」
- 訪問「我的票券」
- 訪問「個人資料」
- 所有頁面應該正常載入數據

---

## ⚠️ 注意事項

### 1. CORS 設定
確保後端 CORS 配置允許 Cookie：
```java
.allowCredentials(true)
.allowedOrigins("http://localhost:5173")
```

### 2. Cookie 屬性
後端設置 Cookie 時應該包含：
- `HttpOnly`：防止 XSS
- `Secure`：HTTPS only (開發環境可選)
- `SameSite=Strict`：防止 CSRF

### 3. Proxy 設定
Vite 的 proxy 應該正確配置：
```javascript
proxy: {
  '/api': {
    target: 'http://localhost:8010',
    changeOrigin: true
  }
}
```

---

## ✅ 修復完成

所有 Token 管理問題已修復！

**現在的行為：**
- ✅ Refresh Token 只在 HttpOnly Cookie 中
- ✅ Access Token 在 localStorage
- ✅ 所有請求自動帶上 Cookie
- ✅ Token 自動刷新
- ✅ 登出正確清除狀態
- ✅ 重新整理頁面後登入狀態保持

---

**修復完成時間：** 2025-12-01  
**建議測試：** 清除 localStorage 後重新登入測試

