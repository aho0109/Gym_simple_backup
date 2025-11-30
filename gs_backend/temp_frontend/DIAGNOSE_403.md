# 🚨 403 問題診斷指南

## 📍 當前狀況

以下端點都返回 403：
```
❌ GET /api/v1/entry-logs/my-logs
❌ GET /api/v1/point-accounts/my-account
❌ GET /api/v1/members/me
❌ GET /api/v1/purchased-tickets/my-tickets
```

這些都是**需要認證**的端點。

---

## 🔍 立即診斷步驟

### 步驟 1：檢查 Token 狀態

在瀏覽器 Console 貼上並執行（我已經創建了腳本）：

```javascript
// 複製 check-token.js 的內容並執行
// 或直接執行以下簡化版：

const token = localStorage.getItem('accessToken')
if (token) {
  const payload = JSON.parse(atob(token.split('.')[1]))
  const exp = new Date(payload.exp * 1000)
  const now = new Date()
  console.log('Token 過期時間:', exp)
  console.log('現在時間:', now)
  console.log('是否過期:', exp < now)
} else {
  console.log('❌ 沒有 Token')
}
```

**可能的結果：**

#### A. 沒有 Token
```
❌ 沒有 Token
```
**原因：** 沒有登入或登入失敗  
**解決：** 重新登入

#### B. Token 已過期
```
Token 過期時間: 2025-12-01 10:00:00
現在時間: 2025-12-01 10:20:00
是否過期: true
```
**原因：** Access Token 過期（預設 15 分鐘）  
**解決：** 
1. 前端應該自動刷新（檢查 Cookie 中的 refresh_token）
2. 如果沒有自動刷新，手動重新登入

#### C. Token 有效
```
Token 過期時間: 2025-12-01 11:00:00
現在時間: 2025-12-01 10:30:00
是否過期: false
```
**原因：** Token 有效但還是 403 → **這表示後端沒有正確認證**  
**繼續步驟 2**

---

### 步驟 2：檢查後端 Console

**後端是否已重啟？**
- ❌ 如果沒重啟 → 立即重啟
- ✅ 如果已重啟 → 查看日誌

**查找 JwtAuthFilter 日誌：**

訪問任何受保護的端點（如 `/api/v1/members/me`），後端 Console **應該**顯示：

```
🔍 JwtAuthFilter - 請求路徑: /api/v1/members/me
✅ JwtAuthFilter - 找到 JWT Token: eyJhbGc...
✅ JwtAuthFilter - 解析出 Email: test@example.com
🔐 JwtAuthFilter - 載入使用者資料: test@example.com
✅ JwtAuthFilter - Token 有效，設置認證
✅ JwtAuthFilter - 認證設置完成，權限: [ROLE_USER]
```

**如果沒有任何日誌：**
1. 後端可能沒有重啟
2. 或者請求根本沒到後端（檢查 Vite proxy）

**如果看到錯誤日誌：**
- `❌ Token 解析失敗` → Token 格式錯誤，重新登入
- `❌ Token 無效或已過期` → Token 過期，需要刷新
- `⚠️ 沒有 Authorization Header` → 前端沒發送 Token

---

### 步驟 3：檢查前端請求

打開 DevTools → Network → 選擇任一失敗的請求

**檢查 Request Headers：**

應該看到：
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWI...
Cookie: refresh_token=eyJhbGciOiJIUzI1NiJ9...
```

**如果沒有 Authorization Header：**
- 前端的 Axios 攔截器沒有正確添加
- localStorage 中的 accessToken 可能是空的

**如果沒有 Cookie：**
- 登入時後端沒有正確設置 Cookie
- 或者瀏覽器清除了 Cookie

---

## 🔧 快速修復方案

### 方案 1：Token 過期 → 重新登入

```javascript
// Console 執行
localStorage.clear()
document.cookie.split(";").forEach(c => {
  document.cookie = c.replace(/^ +/, "").replace(/=.*/, "=;expires=" + new Date().toUTCString() + ";path=/")
})
location.href = '/login'
```

### 方案 2：Token 有效但 403 → 檢查後端日誌

1. **確認後端已重啟**
2. **查看後端 Console 的 JwtAuthFilter 日誌**
3. **根據日誌判斷問題**

### 方案 3：完全沒有日誌 → 檢查連接

```bash
# 測試後端是否運行
curl http://localhost:8010/api/v1/ticket-plans

# 應該返回票券列表（公開端點）
```

如果無法連接：
- 後端沒有運行
- 端口不是 8010
- 防火牆阻擋

---

## 🎯 最可能的原因

### 1. Token 過期（最常見）

**症狀：**
- 登入後一段時間（15分鐘）
- 突然所有請求都 403

**解決：**
- 重新登入
- 或等待前端自動刷新（如果 Cookie 中有 refresh_token）

### 2. 後端沒有重啟

**症狀：**
- SecurityConfig 修改了但沒生效
- JwtAuthFilter 沒有日誌輸出

**解決：**
- 停止後端
- 重新編譯並啟動

### 3. Cookie 沒有正確設置

**症狀：**
- 重新整理後就 403
- Cookie 中沒有 refresh_token

**檢查：**
```javascript
console.log('Cookies:', document.cookie)
// 應該看到: refresh_token=xxx
```

**如果沒有：**
- 登入時後端的 Cookie 設置有問題
- 檢查 AuthController.java 的 buildAuthResponse 方法

### 4. 前端沒有發送 Token

**症狀：**
- Network 中的請求沒有 Authorization Header
- 後端日誌顯示「沒有 Authorization Header」

**檢查：**
```javascript
console.log('Access Token:', localStorage.getItem('accessToken'))
// 應該有值
```

**如果沒有：**
- 重新登入

---

## 📊 診斷流程圖

```
403 錯誤
    |
    ├─→ Token 不存在？
    |       └─→ 重新登入
    |
    ├─→ Token 過期？
    |       └─→ 重新登入或等待自動刷新
    |
    ├─→ 後端沒有日誌？
    |       ├─→ 後端沒重啟 → 重啟後端
    |       └─→ 請求沒到後端 → 檢查 proxy
    |
    └─→ Token 有效但 403？
            ├─→ 後端日誌顯示「Token 無效」→ 格式錯誤，重新登入
            ├─→ 後端日誌顯示「權限不足」→ 檢查 role
            └─→ 後端日誌顯示「Token 有效」→ 檢查 SecurityConfig
```

---

## ✅ 檢查清單

在回報之前，請確認：

- [ ] 後端已重啟（`AuthController.java` 和 `JwtAuthFilter.java` 的修改需要重啟）
- [ ] 已清除 localStorage 並重新登入
- [ ] localStorage 中有 `accessToken` 和 `user`
- [ ] Cookie 中有 `refresh_token`
- [ ] Token 沒有過期（執行 check-token.js）
- [ ] Network 中的請求有 `Authorization` Header
- [ ] 後端 Console 有 JwtAuthFilter 的日誌輸出
- [ ] 檢查過後端日誌中的錯誤訊息

---

## 🆘 如果以上都確認了還是 403

請提供以下資訊：

1. **Token 狀態（執行 check-token.js）：**
   ```
   貼上完整輸出
   ```

2. **後端 Console 日誌：**
   ```
   訪問 /api/v1/members/me 時的完整日誌
   ```

3. **Network 請求 Headers：**
   ```
   Authorization: ?
   Cookie: ?
   ```

4. **後端是否已重啟：** 是 / 否

5. **前端是否已重新登入：** 是 / 否

---

**立即執行：**
1. 在 Console 執行 `check-token.js` 的內容
2. 訪問任一受保護端點
3. 查看後端 Console 的 JwtAuthFilter 日誌
4. 根據日誌判斷問題

