# 🧪 前端測試指南

## ✅ 所有問題已修復

**修復項目：**
1. ✅ Token 存儲機制（Refresh Token 只在 Cookie）
2. ✅ Axios Cookie 支援（withCredentials）
3. ✅ Token 刷新邏輯
4. ✅ 登入/登出/初始化邏輯
5. ✅ 使用者資訊持久化

---

## 🚀 立即測試步驟

### 步驟 1：清除舊數據

在瀏覽器 Console 執行：
```javascript
localStorage.clear()
```

然後重新整理頁面。

---

### 步驟 2：登入

1. 訪問 http://localhost:5173/login
2. 輸入帳號密碼登入
3. 登入成功後應該導向首頁

---

### 步驟 3：檢查存儲（重要！）

#### 3.1 檢查 localStorage
打開 DevTools → Application → Local Storage

**應該看到：**
```
accessToken: "eyJhbGciOiJIUzI1NiJ9..."
user: "{\"memberId\":1,\"name\":\"測試用戶\",\"role\":\"ROLE_USER\"}"
```

**不應該看到：**
```
❌ refreshToken  <-- 這個不應該存在！
```

#### 3.2 檢查 Cookie
打開 DevTools → Application → Cookies → http://localhost:5173

**應該看到：**
```
Name: refreshToken
Value: eyJhbGciOiJIUzI1NiJ9...
HttpOnly: ✓
Secure: ✓ (如果是 HTTPS)
SameSite: Strict
```

---

### 步驟 4：測試各頁面

#### 4.1 我的點數
1. 點擊導航欄「我的點數」
2. 打開 DevTools → Network
3. 應該看到請求：
   - `GET /api/v1/point-accounts/my-account`
   - `GET /api/v1/point-logs/my-logs`
4. 檢查請求 Headers：
   ```
   Authorization: Bearer eyJhbGc...
   Cookie: refreshToken=eyJhbGc...
   ```

**預期結果：**
- ✅ 顯示點數餘額
- ✅ 顯示點數異動記錄（如果有）
- ✅ 無錯誤訊息

#### 4.2 我的票券
1. 點擊「我的票券」
2. 檢查 Network：`GET /api/v1/purchased-tickets/my-tickets`

**預期結果：**
- ✅ 顯示票券列表（如果有）
- ✅ 或顯示「尚無票券」

#### 4.3 個人資料
1. 點擊「個人資料」
2. 檢查 Network：`GET /api/v1/members/me`

**預期結果：**
- ✅ 顯示姓名、Email、手機、角色、註冊時間

#### 4.4 購買票券
1. 點擊「購買票券」
2. 檢查 Network：`GET /api/v1/ticket-plans`

**預期結果：**
- ✅ 顯示票券方案列表
- ✅ 可以篩選場域

---

### 步驟 5：測試重新整理

1. 在任何頁面按 F5 重新整理
2. **預期結果：**
   - ✅ 仍然保持登入狀態
   - ✅ 導航欄顯示使用者名稱
   - ✅ 頁面正常顯示

---

### 步驟 6：測試 Token 刷新（進階）

#### 方法 1：手動測試
1. 打開 DevTools → Application → Local Storage
2. 刪除 `accessToken`
3. 點擊任何需要登入的頁面（如「我的點數」）
4. 檢查 Network：
   - 第一個請求：401 Unauthorized
   - 自動發送：`POST /api/v1/auth/refresh`
   - 重試原請求：成功

**預期結果：**
- ✅ 頁面正常顯示（自動刷新了 Token）
- ✅ localStorage 中的 accessToken 已更新

#### 方法 2：等待過期
1. 等待 accessToken 過期（預設 15 分鐘）
2. 點擊任何頁面
3. 應該自動刷新

---

### 步驟 7：測試登出

1. 點擊導航欄的「登出」按鈕
2. 確認登出

**預期結果：**
- ✅ 導向登入頁
- ✅ localStorage 清空
- ✅ Cookie 中的 refreshToken 被清除
- ✅ 訪問受保護頁面會被導向登入頁

---

## ❌ 常見問題排查

### 問題 1：頁面顯示「載入中...」不消失

**檢查：**
1. 打開 DevTools → Console
2. 查看是否有錯誤訊息
3. 打開 Network 查看 API 請求狀態

**可能原因：**
- 後端未啟動（確認 http://localhost:8010 可訪問）
- CORS 問題（檢查後端 CORS 配置）
- Token 無效（重新登入）

**解決方法：**
```bash
# 1. 確認後端運行
curl http://localhost:8010/api/v1/health

# 2. 重新登入
localStorage.clear()
# 然後重新登入
```

---

### 問題 2：API 請求沒有帶 Cookie

**檢查：**
Network → 選擇任一請求 → Headers → Request Headers

**應該看到：**
```
Cookie: refreshToken=eyJhbGc...
```

**如果沒有：**
1. 確認 `vite.config.js` 的 proxy 設定正確
2. 確認後端 CORS 允許 credentials
3. 重新啟動 Vite dev server

---

### 問題 3：Token 刷新失敗，不斷登出

**檢查：**
Console 是否有「Refresh token failed」

**可能原因：**
- Cookie 中的 refreshToken 無效或過期
- 後端 `/auth/refresh` 端點問題

**解決方法：**
```javascript
// 清除所有數據重新登入
localStorage.clear()
// 然後關閉所有該網站的分頁
// 重新打開並登入
```

---

### 問題 4：重新整理後登出

**檢查：**
1. localStorage 是否有 `accessToken` 和 `user`
2. Cookie 是否有 `refreshToken`

**可能原因：**
- localStorage 未正確保存
- Cookie 被瀏覽器清除

**解決方法：**
確認瀏覽器設定允許 Cookie

---

## 📋 測試檢查清單

### 登入流程
- [ ] 可以成功登入
- [ ] accessToken 存在 localStorage
- [ ] user 資訊存在 localStorage
- [ ] refreshToken 存在 Cookie (HttpOnly)
- [ ] refreshToken **不**在 localStorage

### 頁面功能
- [ ] 個人資料頁面正常顯示
- [ ] 我的點數頁面正常顯示
- [ ] 我的票券頁面正常顯示
- [ ] 我的訂單頁面正常顯示
- [ ] 購買票券頁面正常顯示
- [ ] QR Code 頁面可以產生 QR Code

### Token 刷新
- [ ] 手動刪除 accessToken 後，頁面仍能正常訪問
- [ ] Network 可以看到自動刷新請求

### 重新整理
- [ ] F5 重新整理後仍保持登入
- [ ] 使用者名稱仍顯示在導航欄

### 登出
- [ ] 點擊登出後導向登入頁
- [ ] localStorage 清空
- [ ] 無法訪問受保護頁面

---

## 🎯 預期結果

### 正常的 localStorage
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0QGV4YW1wbGUuY29tIiwiaWF0IjoxNzAxMzU0MDAwLCJleHAiOjE3MDEzNTQ5MDB9.xxx",
  "user": "{\"memberId\":1,\"name\":\"測試用戶\",\"role\":\"ROLE_USER\"}"
}
```

### 正常的 Cookie
```
refreshToken=eyJhbGciOiJIUzI1NiJ9...; HttpOnly; Secure; SameSite=Strict; Path=/; Max-Age=604800
```

### 正常的 API 請求
```http
GET /api/v1/members/me HTTP/1.1
Host: localhost:8010
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Cookie: refreshToken=eyJhbGciOiJIUzI1NiJ9...
```

---

## ✅ 全部測試通過後

恭喜！前端已經正確整合後端的認證機制！

**下一步：**
1. 測試購買票券流程
2. 測試 QR Code 進場
3. 測試管理者功能（如果是管理員）

---

**測試指南版本：** v1.0  
**最後更新：** 2025-12-01

