# 🚀 前端問題快速測試指南

## ⚡ 立即執行

### 1. 重啟後端（必須！）
```bash
# 停止後端
# 重新啟動（AuthController.java 已修改）
```

### 2. 清除前端數據
```javascript
// 瀏覽器 Console
localStorage.clear()
alert('已清除，請重新登入')
location.href = '/login'
```

### 3. 重新登入

---

## 🧪 測試三個問題

### 測試 1：個人資料顯示（最簡單）

1. 登入後點擊「個人資料」
2. **查看 Console**

**應該看到：**
```
=== 開始載入個人資料 ===
個人資料回應: { ... }
✅ 個人資料載入成功: { name: "測試", email: "test@example.com", ... }
user.value: { name: "測試", ... }
loading.value: false
```

**頁面應該顯示：**
- 姓名：測試
- Email：test@example.com
- 手機：0912345678
- 角色：一般會員
- 註冊時間：2025/12/1

**如果沒顯示：**
- 檢查 Console 的 `user.value`，看看是否有資料
- 檢查 Network 的回應格式
- 截圖回報

---

### 測試 2：登出清除 Cookie（很快）

1. **登入前檢查：**
   - DevTools → Application → Cookies
   - 應該沒有 `refresh_token`

2. **登入後檢查：**
   - 應該看到 `refresh_token`

3. **點擊登出**

4. **查看 Console：**
   ```
   === 開始登出 ===
   ✅ 已清除 localStorage
   ✅ refresh_token 已從 Cookie 清除
   ```

5. **再次檢查 Cookies：**
   - `refresh_token` 應該消失了 ✅

**後端 Console 應該看到：**
```
🔓 收到登出請求
🍪 Refresh Token: 存在
✅ 已設置清除 Cookie 的 Header
```

**如果 Cookie 沒清除：**
- 截圖 Network → logout 請求的 Response Headers
- 應該看到 `Set-Cookie: refresh_token=; Max-Age=0; ...`

---

### 測試 3：Token 自動刷新（需要等待）

#### 快速測試方法

**方法 1：手動刪除 Token**
```javascript
// 1. 先確認已登入且頁面正常
// 2. 刪除 accessToken
localStorage.removeItem('accessToken')

// 3. 重新載入頁面
location.reload()

// 4. 點擊任何需要認證的頁面（如「個人資料」）
// 應該會先報錯，然後自動刷新
```

**預期結果：**
```
❌ 回應錯誤: /members/me 401
🔄 Token 過期或無效，嘗試刷新...
🔄 發送刷新請求...
✅ 刷新回應: { code: 200, data: { accessToken: "..." } }
✅ 已更新 Access Token
🔄 重試原請求...
📥 收到回應: /members/me 狀態: 200
✅ 個人資料載入成功
```

**方法 2：等待過期（最真實）**

1. 登入
2. **等待 10 分鐘**（Token 過期時間）
3. 訪問任何頁面
4. 應該自動刷新

**如果沒有自動刷新：**
- 檢查 Console 是否有 401 錯誤
- 如果有 401 但沒有刷新日誌 → 回報
- 如果沒有 401 → Token 可能還沒過期，再等一下

---

## ✅ 成功標準

### 個人資料
- [x] 頁面顯示所有資料
- [x] Console 有載入日誌
- [x] 無錯誤

### 登出
- [x] Console 顯示「refresh_token 已從 Cookie 清除」
- [x] DevTools → Cookies → refresh_token 消失
- [x] 後端 Console 有登出日誌

### Token 刷新
- [x] Token 過期後自動刷新
- [x] 刷新成功後頁面正常顯示
- [x] 無需重新登入

---

## 🐛 如果有問題

### 個人資料不顯示

**檢查 1：Console 日誌**
```
有看到「個人資料載入成功」嗎？
user.value 有值嗎？
```

**檢查 2：Network**
```
/api/v1/members/me 的回應是什麼？
Status: 200 OK？
回應格式正確？
```

**檢查 3：Vue DevTools**
```
Components → Profile → data → user
有值嗎？
```

### Cookie 沒清除

**檢查 1：Network**
```
logout 請求的 Response Headers
有看到 Set-Cookie: refresh_token=; Max-Age=0 嗎？
```

**檢查 2：後端日誌**
```
有看到「已設置清除 Cookie 的 Header」嗎？
```

### Token 沒自動刷新

**檢查 1：是否真的過期？**
```javascript
// 查看 Token
const token = localStorage.getItem('accessToken')
const payload = JSON.parse(atob(token.split('.')[1]))
console.log('過期時間:', new Date(payload.exp * 1000))
console.log('現在時間:', new Date())
```

**檢查 2：有看到 401 嗎？**
```
如果沒有 401，表示 Token 還沒過期
```

**檢查 3：Cookie 中有 refresh_token 嗎？**
```
如果沒有，無法刷新
```

---

**立即開始測試！請回報結果！** 🚀

**測試順序：**
1. 個人資料（最快，3秒）
2. 登出清除（很快，10秒）
3. Token 刷新（需要等待，10分鐘）

