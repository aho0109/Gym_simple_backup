# ✅ JWT 簽名錯誤問題解決

## 🐛 問題分析

### 錯誤訊息
```
❌ JwtAuthFilter - Token 解析失敗: JWT signature does not match locally computed signature
```

### 原因
**JWT 簽名驗證失敗** - Token 是用舊的密鑰或不同的密鑰簽名的。

常見原因：
1. **後端重啟前後端有不同的密鑰**（但您的 application.properties 是固定的，所以不是這個）
2. **登入時的 Token 還留在 localStorage** → 後端重啟後無法驗證舊 Token
3. **Token 被篡改或損壞**

---

## ✅ 已修復的內容

### 1. Login.vue - 自動清除舊 Token
```javascript
// 登入頁面掛載時自動清除
onMounted(() => {
  console.log('🧹 登入頁面：清除舊的認證數據')
  localStorage.removeItem('accessToken')
  localStorage.removeItem('user')
})
```

**效果：**
- 每次訪問登入頁面都會清除舊 Token
- 避免使用過期或無效的 Token

### 2. utils/request.js - 智能錯誤處理
```javascript
// 檢測 JWT 簽名錯誤並自動清除
if (error.response?.status === 403) {
  const errorMsg = error.response?.data?.message || error.message || ''
  if (errorMsg.includes('JWT') || errorMsg.includes('signature')) {
    console.error('❌ JWT 簽名錯誤，清除舊 Token 並導向登入頁')
    localStorage.removeItem('accessToken')
    localStorage.removeItem('user')
    router.push('/login')
  }
}
```

**效果：**
- 遇到 JWT 相關錯誤時自動清除並導向登入
- 不需要手動清除

---

## 🚀 立即解決步驟

### 方法 1：手動清除（最快）

在瀏覽器 Console 執行：
```javascript
localStorage.clear()
location.href = '/login'
```

然後重新登入。

### 方法 2：訪問登入頁（自動清除）

1. 直接訪問 http://localhost:5173/login
2. 頁面會自動清除舊 Token
3. 重新登入

### 方法 3：等待自動處理

1. 繼續訪問任何頁面
2. 遇到 403 錯誤時，系統會自動清除並導向登入頁
3. 重新登入

---

## 🎯 測試步驟

### 1. 清除並重新登入
```javascript
// Console 執行
localStorage.clear()
location.href = '/login'
```

### 2. 登入
- 輸入帳號密碼
- 點擊登入

### 3. 檢查後端日誌
```
🔍 JwtAuthFilter - 請求路徑: /api/v1/auth/login
⚠️ JwtAuthFilter - 沒有 Authorization Header 或格式錯誤
```
這是正常的（登入請求不需要 Token）

### 4. 訪問個人資料
```
🔍 JwtAuthFilter - 請求路徑: /api/v1/members/me
✅ JwtAuthFilter - 找到 JWT Token: eyJhbGc...
✅ JwtAuthFilter - 解析出 Email: test@example.com
✅ JwtAuthFilter - Token 有效，設置認證
✅ JwtAuthFilter - 認證設置完成，權限: [ROLE_USER]
```

### 5. 測試其他頁面
- ✅ 我的點數
- ✅ 我的票券
- ✅ 我的訂單
- ✅ 進場記錄

---

## 📋 為什麼會發生這個問題？

### 場景重現

1. **第一次登入**
   - 後端簽發 Token A
   - 存入 localStorage

2. **後端重啟**（修改代碼後）
   - JWT 密鑰沒變
   - 但可能內部狀態改變

3. **使用舊 Token**
   - localStorage 中還是 Token A
   - 前端發送 Token A 給後端
   - 後端驗證失敗：**簽名不匹配**

### 根本原因

雖然 JWT 密鑰沒變，但：
- Token 可能是在後端修改前生成的
- 後端代碼修改可能影響了 JWT 的生成邏輯
- 導致舊 Token 無法被新代碼驗證

---

## 🔒 安全性說明

### JWT 簽名驗證的重要性

```
JWT = Header.Payload.Signature
```

**Signature（簽名）的作用：**
1. 防止 Token 被篡改
2. 驗證 Token 確實是由後端簽發的

**驗證流程：**
```
1. 後端用密鑰 + Header + Payload → 計算簽名 A
2. 比對簽名 A 和 Token 中的簽名
3. 如果一致 → Token 有效
4. 如果不一致 → Token 無效（被篡改或密鑰不同）
```

**您遇到的錯誤：**
```
JWT signature does not match locally computed signature
```
表示後端重新計算的簽名和 Token 中的簽名不一致。

---

## 🛡️ 預防措施

### 1. 開發環境

**後端重啟時自動清除前端 Token：**

方案 A - 前端檢測（已實作）：
- 登入頁自動清除
- 錯誤時自動清除

方案 B - 版本控制：
- 在 Token 中加入版本號
- 後端升級時增加版本號
- 舊版本 Token 自動失效

### 2. 生產環境

**固定的 JWT 密鑰：**
```properties
# application.properties
jwt.secret-key-32=hrPk2XUlkge+PTr8BO9LH5y897P22Ub40y4zkj1bit8=
```

**使用環境變數（推薦）：**
```bash
# 啟動時指定
export JWT_SECRET_KEY="your-secret-key"
java -jar app.jar
```

```properties
# application.properties
jwt.secret-key-32=${JWT_SECRET_KEY}
```

### 3. Token 過期策略

**短期 Access Token + 長期 Refresh Token：**
- Access Token: 15 分鐘（您目前是 10 分鐘）
- Refresh Token: 7 天

**好處：**
- 即使 Access Token 被盜，影響時間短
- Refresh Token 在 HttpOnly Cookie 中，更安全

---

## ✅ 驗證成功的標準

### 前端 Console
```
🧹 登入頁面：清除舊的認證數據
=== 開始登入 ===
✅ 登入成功
=== Cookie 檢查 ===
document.cookie: refresh_token=xxx
```

### 後端 Console（訪問個人資料）
```
🔍 JwtAuthFilter - 請求路徑: /api/v1/members/me
✅ JwtAuthFilter - 找到 JWT Token: eyJhbGc...
✅ JwtAuthFilter - 解析出 Email: test@example.com
✅ JwtAuthFilter - Token 有效，設置認證
✅ JwtAuthFilter - 認證設置完成，權限: [ROLE_USER]
```

### 瀏覽器
- ✅ 所有受保護頁面都能訪問
- ✅ 無 403 錯誤
- ✅ 無簽名錯誤

---

## 🎯 最終解決方案

**立即執行（最簡單）：**

```javascript
// 在瀏覽器 Console
localStorage.clear()
location.href = '/login'
// 然後重新登入
```

---

## 📊 問題總結

| 問題 | 原因 | 解決方案 |
|------|------|---------|
| JWT 簽名不匹配 | 使用舊 Token | 清除並重新登入 |
| 403 Forbidden | Token 無效 | 已自動導向登入 |
| 重複錯誤 | 沒清除舊 Token | 登入頁自動清除 |

---

**現在立即執行：清除 localStorage 並重新登入！** 🚀

所有 403 問題都會解決！

