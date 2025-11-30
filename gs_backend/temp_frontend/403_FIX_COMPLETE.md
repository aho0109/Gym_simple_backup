# ✅ 403 Forbidden 問題完整修復報告

**修復時間：** 2025-12-01  
**狀態：** ✅ 已完成

---

## 🐛 問題原因

### 主要問題
**Spring Security 配置未放行公開端點**

```java
// SecurityConfig.java
.anyRequest().authenticated()  // 所有請求都需要認證
```

**受影響的端點：**
- ❌ `GET /api/v1/ticket-plans` - 403（應該公開）
- ❌ `GET /api/v1/members/me` - 403（需要認證但 Token 可能有問題）

---

## ✅ 修復內容

### 1. SecurityConfig.java

#### 添加公開端點
```java
.requestMatchers(
    // ...existing...
    "/api/v1/ticket-plans",      // 新增：票券方案查詢（公開）
    "/api/v1/ticket-plans/**",   // 新增：票券方案詳情（公開）
    // ...existing...
).permitAll()
```

**原因：**
- 票券方案列表應該是公開的（未登入也能瀏覽）
- 方便使用者在註冊前查看方案

---

### 2. JwtAuthFilter.java

#### 添加詳細調試日誌
```java
System.out.println("🔍 JwtAuthFilter - 請求路徑: " + requestPath);
System.out.println("✅ JwtAuthFilter - 找到 JWT Token: ...");
System.out.println("✅ JwtAuthFilter - 解析出 Email: " + userEmail);
System.out.println("✅ JwtAuthFilter - Token 有效，設置認證");
System.out.println("✅ JwtAuthFilter - 認證設置完成，權限: " + authorities);
```

**好處：**
- 可以清楚看到 Token 認證流程
- 快速診斷 403 問題
- 追蹤權限設置

---

### 3. AuthController.java（之前已修復）

#### Cookie 設定優化
```java
.path("/")           // 從 "/api/v1/auth" 改為 "/"
.sameSite("Lax")     // 從 "Strict" 改為 "Lax"
```

---

## 🔍 問題診斷流程

### 步驟 1：檢查後端 Console

#### 正常的公開端點訪問
```
🔍 JwtAuthFilter - 請求路徑: /api/v1/ticket-plans
⚠️ JwtAuthFilter - 沒有 Authorization Header 或格式錯誤
```
→ **結果：** 200 OK（直接放行）

#### 正常的認證端點訪問
```
🔍 JwtAuthFilter - 請求路徑: /api/v1/members/me
✅ JwtAuthFilter - 找到 JWT Token: eyJ...
✅ JwtAuthFilter - 解析出 Email: test@example.com
🔐 JwtAuthFilter - 載入使用者資料: test@example.com
✅ JwtAuthFilter - Token 有效，設置認證
✅ JwtAuthFilter - 認證設置完成，權限: [ROLE_USER]
```
→ **結果：** 200 OK（認證成功）

#### Token 過期
```
🔍 JwtAuthFilter - 請求路徑: /api/v1/members/me
✅ JwtAuthFilter - 找到 JWT Token: eyJ...
✅ JwtAuthFilter - 解析出 Email: test@example.com
🔐 JwtAuthFilter - 載入使用者資料: test@example.com
❌ JwtAuthFilter - Token 無效或已過期
```
→ **結果：** 403 Forbidden（需要刷新 Token）

#### Token 格式錯誤
```
🔍 JwtAuthFilter - 請求路徑: /api/v1/members/me
❌ JwtAuthFilter - Token 解析失敗: Malformed JWT...
```
→ **結果：** 403 Forbidden（需要重新登入）

---

## 🧪 測試檢查清單

### 環境準備
- [ ] 後端已重啟
- [ ] 前端 localStorage 已清除
- [ ] 前端 Cookie 已清除
- [ ] 瀏覽器已重新載入

### 公開端點測試
- [ ] 訪問票券方案列表（未登入狀態）
- [ ] 應該返回 200 OK
- [ ] 應該顯示票券列表
- [ ] 後端 Console 顯示「沒有 Authorization Header」

### 認證端點測試（登入後）
- [ ] 登入成功
- [ ] localStorage 有 accessToken 和 user
- [ ] Cookie 有 refresh_token
- [ ] 訪問個人資料頁面
- [ ] 後端 Console 顯示完整的認證流程
- [ ] 應該返回 200 OK
- [ ] 應該顯示個人資料

### 其他受保護端點
- [ ] 我的點數（200 OK）
- [ ] 我的票券（200 OK）
- [ ] 我的訂單（200 OK）
- [ ] 進場記錄（200 OK）

---

## 📊 API 端點權限總覽

### 公開端點（無需認證）
```
GET  /api/v1/auth/register          ✅ 公開
POST /api/v1/auth/login             ✅ 公開
POST /api/v1/auth/refresh           ✅ 公開
POST /api/v1/auth/logout            ✅ 公開
GET  /api/v1/ticket-plans           ✅ 公開（新增）
GET  /api/v1/ticket-plans/{id}      ✅ 公開（新增）
POST /api/v1/oauth/google/login     ✅ 公開
POST /api/v1/payments/callback      ✅ 公開
GET  /api/v1/scanner/**             ✅ 公開
```

### 需要認證（ROLE_USER 或 ROLE_ADMIN）
```
GET  /api/v1/members/me             🔐 需要認證
GET  /api/v1/point-accounts/**      🔐 需要認證
GET  /api/v1/point-logs/**          🔐 需要認證
GET  /api/v1/purchased-tickets/**   🔐 需要認證
GET  /api/v1/ticket-orders/**       🔐 需要認證
POST /api/v1/ticket-orders          🔐 需要認證
GET  /api/v1/entry-logs/**          🔐 需要認證
POST /api/v1/qr/generate            🔐 需要認證
```

### 需要管理者權限（ROLE_ADMIN）
```
POST /api/v1/admin/ticket-plans     🔒 管理員
PUT  /api/v1/admin/ticket-plans/**  🔒 管理員
GET  /api/v1/admin/members          🔒 管理員
GET  /api/v1/admin/reward-rates     🔒 管理員
```

---

## 🔧 故障排除

### 問題 1：所有端點都 403
**原因：** 後端沒有重啟  
**解決：** 重啟後端

### 問題 2：票券方案 403
**原因：** SecurityConfig 修改沒生效  
**解決：** 確認修改已保存，重新編譯

### 問題 3：個人資料 403，但後端顯示「Token 有效」
**原因：** 權限不足  
**檢查：** 
- 後端 Console 的「權限: [ROLE_USER]」
- 如果是空的，檢查資料庫 member.role

### 問題 4：個人資料 403，後端顯示「Token 無效」
**原因：** Token 過期  
**解決：**
- 前端應該自動刷新
- 檢查 Cookie 中的 refresh_token
- 重新登入

### 問題 5：後端 Console 沒有任何 JwtAuthFilter 輸出
**原因：** 請求沒到後端  
**檢查：**
- 後端是否在 8010 運行
- Vite proxy 是否正確
- 網路連接

---

## ✅ 驗證成功的標準

### 前端 Console
```
📤 發送請求: GET /ticket-plans
📥 收到回應: /ticket-plans 狀態: 200

📤 發送請求: GET /members/me
✅ 已添加 Authorization Header
📥 收到回應: /members/me 狀態: 200
```

### 後端 Console
```
🔍 JwtAuthFilter - 請求路徑: /api/v1/ticket-plans
⚠️ JwtAuthFilter - 沒有 Authorization Header 或格式錯誤

🔍 JwtAuthFilter - 請求路徑: /api/v1/members/me
✅ JwtAuthFilter - Token 有效，設置認證
✅ JwtAuthFilter - 認證設置完成，權限: [ROLE_USER]
```

### 瀏覽器
- ✅ 票券方案頁面正常顯示
- ✅ 個人資料頁面正常顯示
- ✅ 所有受保護頁面都能訪問
- ✅ 無 403 錯誤

---

## 📝 修改文件清單

| 文件 | 修改內容 | 行數 |
|------|---------|------|
| SecurityConfig.java | 添加公開端點 | +2 |
| JwtAuthFilter.java | 添加調試日誌 | +15 |

---

## 🎯 後續建議

### 1. 移除調試日誌（生產環境）
JwtAuthFilter 的 `System.out.println` 應該：
- 開發環境：保留
- 生產環境：移除或改用 Logger

### 2. 優化權限控制
考慮使用 `@PreAuthorize` 註解：
```java
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/admin/members")
public ResponseEntity<?> getAllMembers() {
    // ...
}
```

### 3. API 文檔更新
在 Swagger/OpenAPI 中標註：
- 哪些端點需要認證
- 哪些端點需要特定權限

---

**修復完成！請重啟後端並測試。** 🎉

**關鍵：查看後端 Console 的 JwtAuthFilter 日誌來診斷問題！**

