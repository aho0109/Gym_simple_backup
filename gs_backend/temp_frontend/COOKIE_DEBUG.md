# 🔍 Cookie 問題排查與修復方案

## 問題分析

### 後端 Cookie 設定
```java
ResponseCookie.from("refresh_token", result.getRefreshToken())
    .httpOnly(true)
    .secure(false)        // 開發環境
    .path("/api/v1/auth") // Cookie 只在這個路徑下發送
    .maxAge(7 * 24 * 60 * 60)
    .sameSite("Strict")
    .build()
```

### 問題點
1. Cookie 名稱是 `refresh_token`（下劃線）
2. Cookie path 是 `/api/v1/auth`
3. 前端請求路徑也是 `/api/v1/auth/xxx`，理論上應該帶上 Cookie
4. 重新整理後 Cookie 消失 → 可能是 Cookie 沒有正確設置

---

## 🔧 立即修復方案

### 方案 1：修改後端 Cookie 設定（推薦）

修改 `AuthController.java` 的 Cookie path：

```java
// 從
.path("/api/v1/auth")

// 改為
.path("/")  // 讓所有路徑都帶上 Cookie
```

**原因：**
- 當前設定 Cookie 只在 `/api/v1/auth/*` 路徑下發送
- 但其他 API 如 `/api/v1/members/me` 不會帶上 Cookie
- 雖然其他 API 不需要 refresh_token，但統一設為 `/` 更簡單

### 方案 2：前端添加調試（立即執行）

在前端添加詳細的 Cookie 檢查：

```javascript
// 在登入成功後檢查
console.log('=== Cookie 檢查 ===')
console.log('所有 Cookies:', document.cookie)
console.log('localStorage:', localStorage)
```

---

## 🧪 調試步驟

### 步驟 1：清除所有數據
```javascript
// 在瀏覽器 Console 執行
localStorage.clear()
document.cookie.split(";").forEach(function(c) { 
  document.cookie = c.replace(/^ +/, "").replace(/=.*/, "=;expires=" + new Date().toUTCString() + ";path=/"); 
});
location.reload()
```

### 步驟 2：登入並檢查
1. 打開 DevTools → Network
2. 登入
3. 找到 `POST /api/v1/auth/login` 請求
4. 查看 Response Headers，應該有：
   ```
   Set-Cookie: refresh_token=xxx; Path=/api/v1/auth; HttpOnly; SameSite=Strict; Max-Age=604800
   ```

### 步驟 3：檢查 Cookie 是否設置成功
1. DevTools → Application → Cookies → http://localhost:5173
2. 應該看到 `refresh_token`
3. 檢查屬性：
   - Path: /api/v1/auth
   - HttpOnly: ✓
   - SameSite: Strict

### 步驟 4：重新整理頁面
1. 按 F5
2. 再次檢查 Application → Cookies
3. **如果 Cookie 消失了，問題在於瀏覽器的 Cookie 策略**

---

## 🎯 可能的問題和解決方案

### 問題 1：SameSite=Strict 太嚴格

**現象：** Cookie 在跨域或某些情況下不會發送

**解決方案：** 改為 `Lax`
```java
.sameSite("Lax")  // 而不是 "Strict"
```

### 問題 2：Cookie Path 不匹配

**現象：** 只有訪問 `/api/v1/auth/*` 才帶 Cookie

**解決方案：** 改為根路徑
```java
.path("/")
```

### 問題 3：前端和後端不在同一域

**現象：** localhost:5173 → localhost:8010

**檢查：** Vite proxy 是否正確配置
```javascript
// vite.config.js 應該有
proxy: {
  '/api': {
    target: 'http://localhost:8010',
    changeOrigin: true
  }
}
```

### 問題 4：瀏覽器安全策略

**現象：** Chrome 某些版本對 SameSite 有嚴格限制

**解決方案：**
1. 使用 `SameSite=Lax`
2. 或者前後端使用相同 origin（通過 proxy）

---

## 📝 建議的後端修改

修改 `AuthController.java` 第 133-140 行：

```java
private ResponseEntity<ApiResponse<AuthResponse>> buildAuthResponse(AuthResult result) {
    // 1. 建立 HttpOnly Cookie
    ResponseCookie cookie = ResponseCookie.from(REFRESH_TOKEN_COOKIE_NAME, result.getRefreshToken())
            .httpOnly(true)
            .secure(false) // 開發環境 false
            .path("/")     // 改為根路徑，讓所有請求都帶上（簡化）
            .maxAge(REFRESH_TOKEN_MAX_AGE)
            .sameSite("Lax") // 改為 Lax，Strict 太嚴格
            .build();
    // ...
}
```

---

## 🔍 前端調試代碼

在 `stores/auth.js` 的 login 方法中添加：

```javascript
async function login(credentials) {
  try {
    const response = await loginApi(credentials)
    
    console.log('=== 登入回應 ===')
    console.log('Status:', response.status)
    console.log('Headers:', response.headers)
    console.log('Set-Cookie:', response.headers['set-cookie'])
    console.log('Data:', response.data)
    
    if (response.data.code === 200) {
      // ... 原有代碼
      
      // 檢查 Cookie
      setTimeout(() => {
        console.log('=== 登入後檢查 ===')
        console.log('document.cookie:', document.cookie)
        console.log('localStorage:', {
          accessToken: localStorage.getItem('accessToken'),
          user: localStorage.getItem('user')
        })
      }, 100)
      
      return { success: true }
    }
  } catch (error) {
    console.error('登入錯誤:', error)
    return { success: false, message: error.message }
  }
}
```

---

## ✅ 完整測試流程

1. **修改後端**（如果可以）
   - Cookie path 改為 `/`
   - SameSite 改為 `Lax`

2. **清除舊數據**
   ```javascript
   localStorage.clear()
   // 清除所有 Cookie
   document.cookie.split(";").forEach(c => {
     document.cookie = c.replace(/^ +/, "").replace(/=.*/, "=;expires=" + new Date().toUTCString() + ";path=/")
   })
   ```

3. **重新啟動**
   - 重啟後端
   - 重啟前端（Ctrl+C 然後 npm run dev）

4. **登入測試**
   - 打開 DevTools → Network
   - 登入
   - 檢查 Response Headers
   - 檢查 Cookies

5. **重新整理測試**
   - F5 重新整理
   - 檢查 Cookie 是否還在
   - 檢查登入狀態是否保持

---

## 🎯 預期結果

### 登入成功後

**Network → login 請求 → Response Headers:**
```
Set-Cookie: refresh_token=eyJ...; Path=/; HttpOnly; SameSite=Lax; Max-Age=604800
```

**Application → Cookies:**
```
Name: refresh_token
Value: eyJ...
Path: /
HttpOnly: ✓
SameSite: Lax
Expires: (7天後)
```

**localStorage:**
```javascript
{
  "accessToken": "eyJ...",
  "user": "{\"memberId\":1,\"name\":\"測試\",\"role\":\"ROLE_USER\"}"
}
```

### 重新整理後

- ✅ Cookie 仍在
- ✅ localStorage 仍在
- ✅ 登入狀態保持
- ✅ 導航欄顯示使用者名稱

---

**立即執行：** 先在前端添加調試代碼，看看登入時是否真的收到 Set-Cookie Header！

