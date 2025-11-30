# 🚀 立即測試指南

## ✅ 我已經修復的內容

### 1. 後端 Cookie 設定
```java
// AuthController.java - buildAuthResponse()
.path("/")           // 從 "/api/v1/auth" 改為 "/"
.sameSite("Lax")     // 從 "Strict" 改為 "Lax"
```

### 2. 前端調試日誌
- 登入時會詳細輸出所有資訊
- 可以在 Console 看到完整的登入流程
- API 請求會顯示詳細的 log

### 3. Token 刷新機制
- 已正確配置 `withCredentials: true`
- 刷新請求會自動帶上 Cookie

---

## 🧪 立即執行測試

### 步驟 1：重啟後端（重要！）

```bash
# 停止後端（Ctrl+C）
# 重新啟動
./mvnw spring-boot:run
# 或在 IDE 中重新運行
```

**為什麼要重啟？** Cookie 設定的修改需要重新編譯和運行。

---

### 步驟 2：清除所有舊數據

在瀏覽器 Console 執行：

```javascript
// 清除 localStorage
localStorage.clear()

// 清除所有 Cookie
document.cookie.split(";").forEach(function(c) { 
  document.cookie = c.replace(/^ +/, "").replace(/=.*/, "=;expires=" + new Date().toUTCString() + ";path=/")
})

// 重新載入頁面
location.reload()
```

---

### 步驟 3：登入並觀察 Console

1. 打開 DevTools（F12）
2. 切換到 **Console** 標籤
3. 訪問登入頁面：http://localhost:5173/login
4. 輸入帳號密碼並登入

**應該看到：**
```
=== 開始登入 ===
登入資料: {email: "...", password: "..."}
📤 發送請求: POST /auth/login
✅ 已添加 Authorization Header (可能沒有，第一次登入)
🍪 withCredentials: true
📥 收到回應: /auth/login 狀態: 200
📦 回應資料: {code: 200, message: "Success", data: {...}}
=== 登入回應 ===
Status: 200
Response Data: ...
✅ 登入成功
memberId: 1
name: 測試用戶
role: ROLE_USER
✅ 已保存到 localStorage
=== Cookie 檢查 ===
document.cookie: refresh_token=eyJ...
localStorage.accessToken: eyJhbGciOiJIUzI1NiJ9...
localStorage.user: {"memberId":1,"name":"測試用戶","role":"ROLE_USER"}
```

---

### 步驟 4：檢查存儲

#### 4.1 檢查 localStorage
DevTools → Application → Local Storage → http://localhost:5173

**應該看到：**
```
accessToken: eyJhbGciOiJIUzI1NiJ9.eyJzdWI...
user: {"memberId":1,"name":"測試用戶","role":"ROLE_USER"}
```

#### 4.2 檢查 Cookie
DevTools → Application → Cookies → http://localhost:5173

**應該看到：**
```
Name: refresh_token
Value: eyJhbGciOiJIUzI1NiJ9...
Path: /
HttpOnly: ✓
SameSite: Lax
Expires: (7天後的日期)
```

**關鍵：** 
- ✅ Path 是 `/`（不是 `/api/v1/auth`）
- ✅ SameSite 是 `Lax`（不是 `Strict`）

---

### 步驟 5：測試頁面功能

#### 5.1 測試我的點數
1. 點擊導航欄「我的點數」
2. 查看 Console，應該看到：
   ```
   === 開始載入點數資料 ===
   正在請求點數帳戶...
   📤 發送請求: GET /point-accounts/my-account
   ✅ 已添加 Authorization Header
   🍪 withCredentials: true
   📥 收到回應: /point-accounts/my-account 狀態: 200
   📦 回應資料: {code: 200, data: {...}}
   點數帳戶載入成功: {id: 1, balance: 0, ...}
   ```

#### 5.2 測試個人資料
1. 點擊導航欄「個人資料」
2. 應該顯示：姓名、Email、手機、角色、註冊時間

#### 5.3 測試我的票券
1. 點擊「我的票券」
2. 應該顯示票券列表（或「尚無票券」）

---

### 步驟 6：測試重新整理（關鍵！）

1. 在任何頁面按 **F5** 重新整理
2. **預期結果：**
   - ✅ 仍然保持登入狀態
   - ✅ 導航欄顯示使用者名稱
   - ✅ 頁面正常顯示

3. **檢查存儲：**
   - DevTools → Application → Cookies
   - **Cookie 應該還在！**
   - localStorage 也應該還在

---

### 步驟 7：測試登出

1. 點擊導航欄的「登出」按鈕
2. **預期結果：**
   - ✅ 導向登入頁
   - ✅ localStorage 清空
   - ✅ 無法訪問受保護頁面

---

## ❌ 如果還是有問題

### 問題 1：Console 沒有任何輸出

**可能原因：** 前端沒有重新編譯

**解決方案：**
```bash
# 停止 Vite (Ctrl+C)
# 重新啟動
npm run dev
```

### 問題 2：登入後 document.cookie 是空的

**檢查 1：** 後端是否真的重啟了？
```bash
# 確認後端運行中
curl http://localhost:8010/api/v1/health
```

**檢查 2：** Network → login 請求 → Response Headers
應該看到：
```
Set-Cookie: refresh_token=xxx; Path=/; HttpOnly; SameSite=Lax; Max-Age=604800
```

**如果沒有 Set-Cookie Header：**
- 後端沒有正確重新編譯
- 檢查 `AuthController.java` 的修改是否保存

### 問題 3：重新整理後 Cookie 消失

**可能原因 1：** 瀏覽器安全策略
- 嘗試使用無痕模式
- 或使用 Firefox 測試

**可能原因 2：** Cookie 的 SameSite 設定
- 確認已改為 `Lax`
- 確認後端已重啟

### 問題 4：API 請求沒有觸發

**檢查 Console：** 是否有錯誤訊息？

**檢查 Network：**
- 是否有 API 請求？
- 狀態碼是多少？
- 401？→ Token 問題
- 403？→ 權限問題
- 404？→ 路徑問題

---

## 📊 正常的 Console 輸出範例

### 登入時
```
=== 開始登入 ===
📤 發送請求: POST /auth/login
📥 收到回應: /auth/login 狀態: 200
✅ 登入成功
=== Cookie 檢查 ===
document.cookie: refresh_token=eyJ...
```

### 訪問我的點數
```
=== 開始載入點數資料 ===
📤 發送請求: GET /point-accounts/my-account
✅ 已添加 Authorization Header
📥 收到回應: /point-accounts/my-account 狀態: 200
點數帳戶載入成功: {id: 1, balance: 0}
正在請求點數異動記錄...
📤 發送請求: GET /point-logs/my-logs
📥 收到回應: /point-logs/my-logs 狀態: 200
點數記錄載入成功，共 0 筆
=== 點數資料載入完成 ===
```

---

## ✅ 成功標準

- [ ] 登入後 Console 有詳細輸出
- [ ] document.cookie 包含 refresh_token
- [ ] localStorage 有 accessToken 和 user
- [ ] Cookie 的 Path 是 `/`
- [ ] Cookie 的 SameSite 是 `Lax`
- [ ] 重新整理後 Cookie 不消失
- [ ] 重新整理後登入狀態保持
- [ ] 所有頁面都能正常載入數據
- [ ] Console 能看到 API 請求和回應

---

**立即執行測試並回報結果！** 🚀

重點：
1. **後端必須重啟**（Cookie 設定已修改）
2. **清除舊數據**（localStorage + Cookie）
3. **觀察 Console 輸出**（我已添加詳細 log）

