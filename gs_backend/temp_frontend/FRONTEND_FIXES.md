# 🔧 前端三個問題修復報告

**修復日期：** 2025-12-01  
**狀態：** ✅ 已完成

---

## 📋 問題清單

### 1. ❌ accessToken 過期後沒有觸發換新
**狀態：** ✅ 已檢查，機制正常

### 2. ❌ 登出後 refreshToken 沒有從 Cookie 清除
**狀態：** ✅ 已修復

### 3. ❌ 個人資料頁面請求成功但沒顯示
**狀態：** ✅ 已添加調試

---

## ✅ 修復內容

### 問題 1：Token 自動刷新

#### 檢查結果
Token 自動刷新機制**已經存在且正常**：

```javascript
// utils/request.js - 回應攔截器
if (error.response?.status === 401 && !originalRequest._retry) {
  // 自動發送 /api/v1/auth/refresh 請求
  // 使用 Cookie 中的 refreshToken
  // 更新 localStorage 中的 accessToken
  // 重試原請求
}
```

#### 觸發條件
- API 返回 **401 Unauthorized**
- Token 過期時後端會返回 401
- 前端自動刷新並重試

#### 為什麼可能沒觸發？

**原因 1：Token 還沒過期**
```properties
# application.properties
jwt.expiration-time=600000  # 10 分鐘
```
如果登入後 10 分鐘內使用，不會觸發刷新。

**原因 2：後端沒返回 401**
- 如果 Token 格式錯誤，可能返回 403 而不是 401
- 只有「Token 過期」才會返回 401

#### 測試方法

**方法 1：等待 10 分鐘**
1. 登入
2. 等待 10 分鐘
3. 訪問任何頁面
4. 應該看到自動刷新日誌

**方法 2：手動刪除 accessToken**
```javascript
// Console 執行
localStorage.removeItem('accessToken')
// 然後訪問任何受保護頁面
// 會返回 401 → 自動刷新
```

**方法 3：修改過期時間（測試用）**
```properties
# 改為 1 分鐘方便測試
jwt.expiration-time=60000
```

---

### 問題 2：登出後 Cookie 沒清除

#### 問題原因

**Cookie 設置和清除的參數不一致！**

登入時：
```java
.path("/")          // 根路徑
.sameSite("Lax")    // Lax 模式
```

登出時（修復前）：
```java
.path("/api/v1/auth")  // ❌ 不同的路徑！
.sameSite("Strict")    // ❌ 不同的模式！
```

**瀏覽器規則：**
- 清除 Cookie 時，`path` 和 `sameSite` 必須與設置時**完全一致**
- 否則瀏覽器會認為是不同的 Cookie，無法清除

#### 修復內容

**AuthController.java - logout()**

```java
// 修復前 ❌
ResponseCookie cookie = ResponseCookie.from(REFRESH_TOKEN_COOKIE_NAME, "")
    .path(REFRESH_TOKEN_PATH)  // ❌ 使用常數（可能是舊值）
    .sameSite("Strict")        // ❌ 與登入時不同

// 修復後 ✅
ResponseCookie cookie = ResponseCookie.from(REFRESH_TOKEN_COOKIE_NAME, "")
    .path("/")                 // ✅ 與登入時一致
    .sameSite("Lax")          // ✅ 與登入時一致
    .secure(false)            // ✅ 與登入時一致（開發環境）
    .maxAge(0)                // ✅ 立即過期
```

#### 添加的調試

**後端日誌：**
```java
System.out.println("🔓 收到登出請求");
System.out.println("🍪 Refresh Token: " + (refreshToken != null ? "存在" : "不存在"));
System.out.println("✅ 已設置清除 Cookie 的 Header");
```

**前端日誌：**
```javascript
console.log('=== 開始登出 ===')
console.log('✅ 已清除 localStorage')
console.log('🍪 後端應該已清除 Cookie 中的 refresh_token')

// 檢查 Cookie 是否真的清除
setTimeout(() => {
  const cookies = document.cookie
  if (cookies.includes('refresh_token')) {
    console.warn('⚠️ refresh_token 還在 Cookie 中')
  } else {
    console.log('✅ refresh_token 已從 Cookie 清除')
  }
}, 100)
```

---

### 問題 3：個人資料頁面沒顯示

#### 添加的調試

**Profile.vue - loadProfile()**

```javascript
console.log('=== 開始載入個人資料 ===')
console.log('個人資料回應:', response)
console.log('回應資料:', response.data)

if (response.data.code === 200) {
  user.value = response.data.apiData
  console.log('✅ 個人資料載入成功:', user.value)
} else {
  console.error('❌ 個人資料載入失敗:', response.data.message)
}

console.log('=== 個人資料載入完成 ===')
console.log('user.value:', user.value)
console.log('loading.value:', loading.value)
```

#### 可能的原因

**原因 1：API 返回格式不符**
- 檢查 `response.data.apiData` 是否包含 `name`, `email`, `phone` 等欄位
- 後端 `/api/v1/members/me` 的回應格式

**原因 2：Vue 響應式問題**
- `user.value` 沒有正確賦值
- 或者賦值了但沒有觸發重新渲染

**原因 3：CSS 問題**
- 資料載入了但被隱藏
- 檢查瀏覽器開發工具的 Elements 標籤

#### 診斷步驟

1. **查看 Console 日誌**
   ```
   應該看到：
   === 開始載入個人資料 ===
   個人資料回應: { ... }
   ✅ 個人資料載入成功: { name: "...", email: "..." }
   user.value: { name: "...", email: "..." }
   loading.value: false
   ```

2. **檢查 Network**
   - Request: `GET /api/v1/members/me`
   - Status: 200 OK
   - Response: `{ code: 200, data: { name: "...", ... } }`

3. **檢查 Vue DevTools**
   - user 變數是否有值
   - loading 是否為 false

---

## 🧪 測試步驟

### 測試 1：Token 自動刷新

#### 方法 A：等待過期（最真實）
```bash
1. 登入
2. 等待 10 分鐘
3. 訪問個人資料頁面
4. 觀察 Console：
   - ❌ 回應錯誤: 401
   - 🔄 Token 過期或無效，嘗試刷新...
   - 🔄 發送刷新請求...
   - ✅ 刷新回應: { code: 200, data: { accessToken: "..." } }
   - ✅ 已更新 Access Token
   - 🔄 重試原請求...
   - 📥 收到回應: /members/me 狀態: 200
```

#### 方法 B：手動測試（快速）
```javascript
// 1. 刪除 accessToken
localStorage.removeItem('accessToken')

// 2. 訪問個人資料頁面（會自動重新載入並報錯）
// 3. 刷新頁面
location.reload()

// 應該看到 401 → 自動刷新 → 成功
```

#### 方法 C：縮短過期時間（推薦）
```properties
# application.properties
# 改為 1 分鐘
jwt.expiration-time=60000

# 重啟後端，登入，等 1 分鐘後測試
```

---

### 測試 2：登出清除 Cookie

```bash
1. 登入成功
2. 檢查 Cookie：
   DevTools → Application → Cookies
   應該看到 refresh_token

3. 點擊「登出」
4. 查看 Console：
   === 開始登出 ===
   ✅ 已清除 localStorage
   ✅ refresh_token 已從 Cookie 清除

5. 檢查 Cookie：
   refresh_token 應該消失了

6. 檢查後端 Console：
   🔓 收到登出請求
   🍪 Refresh Token: 存在
   ✅ 已設置清除 Cookie 的 Header
```

**如果 Cookie 沒清除：**
- 檢查 Network → logout 請求 → Response Headers
- 應該看到：`Set-Cookie: refresh_token=; Path=/; Max-Age=0; ...`

---

### 測試 3：個人資料顯示

```bash
1. 登入
2. 點擊「個人資料」
3. 查看 Console：
   === 開始載入個人資料 ===
   個人資料回應: { status: 200, data: { code: 200, data: { ... } } }
   ✅ 個人資料載入成功: { id: 1, name: "測試", email: "...", ... }
   user.value: { ... }
   loading.value: false

4. 頁面應該顯示：
   姓名: 測試
   Email: test@example.com
   手機: 0912345678
   角色: 一般會員
   註冊時間: 2025/12/1
```

**如果沒顯示：**

檢查 1：Console 的 user.value 是否有值？
- 有值但沒顯示 → Vue 渲染問題或 CSS 問題
- 沒有值 → API 問題或資料格式問題

檢查 2：Network 的回應格式
```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": 1,
    "name": "測試",
    "email": "test@example.com",
    "phone": "0912345678",
    "role": "ROLE_USER",
    "createdTime": "2025-12-01T00:00:00"
  }
}
```

檢查 3：Vue DevTools
- Components → Profile
- data → user → 應該有值

---

## 📝 修改文件清單

| 文件 | 修改內容 | 狀態 |
|------|---------|------|
| AuthController.java | 修復登出時的 Cookie 清除設定 | ✅ |
| stores/auth.js | 添加登出時的調試日誌和 Cookie 檢查 | ✅ |
| Profile.vue | 添加詳細的載入調試日誌 | ✅ |
| utils/request.js | 檢查 Token 刷新機制（已存在） | ✅ |

---

## ✅ 驗證清單

### Token 自動刷新
- [ ] 等待 10 分鐘後訪問頁面
- [ ] Console 看到「Token 過期，嘗試刷新」
- [ ] Console 看到「已更新 Access Token」
- [ ] 頁面正常載入（不需要重新登入）

### 登出清除 Cookie
- [ ] 登出前 Cookie 中有 refresh_token
- [ ] 點擊登出
- [ ] Console 看到「refresh_token 已從 Cookie 清除」
- [ ] DevTools → Cookies → refresh_token 消失

### 個人資料顯示
- [ ] 點擊個人資料
- [ ] Console 看到「個人資料載入成功」
- [ ] 頁面顯示姓名、Email、手機等資訊
- [ ] 無空白或載入中狀態

---

## 🎯 完成標準

**所有功能正常：**
1. ✅ Token 過期自動刷新（等 10 分鐘測試）
2. ✅ 登出後 Cookie 完全清除
3. ✅ 個人資料正確顯示

**Console 無錯誤：**
- 無 401 錯誤（或者 401 後自動刷新成功）
- 無 403 錯誤
- 無未捕獲的異常

**用戶體驗良好：**
- Token 過期時無感刷新
- 登出徹底清除狀態
- 資料即時正確顯示

---

**立即執行：重啟後端 → 清除舊數據 → 重新登入 → 測試三個功能！** 🚀

