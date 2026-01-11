# 🎯 立即解決 JWT 簽名錯誤

## ⚡ 一鍵解決

在瀏覽器 Console 貼上並執行：

```javascript
localStorage.clear()
alert('✅ 已清除舊 Token，即將跳轉到登入頁')
location.href = '/login'
```

然後重新登入，問題就解決了！

---

## ✅ 已修復的內容

### 1. 登入頁自動清除
- 訪問登入頁時自動清除舊 Token
- 避免使用過期或無效的 Token

### 2. 智能錯誤處理
- 遇到 JWT 簽名錯誤時自動清除並導向登入
- 不需要手動操作

---

## 🧪 驗證步驟

### 1. 清除並登入（上面已執行）

### 2. 檢查登入成功

**前端 Console 應該看到：**
```
🧹 登入頁面：清除舊的認證數據
=== 開始登入 ===
✅ 登入成功
```

**後端 Console 應該看到：**
```
🔍 JwtAuthFilter - 請求路徑: /api/v1/auth/login
⚠️ JwtAuthFilter - 沒有 Authorization Header 或格式錯誤
```

### 3. 訪問個人資料

**後端 Console 應該看到：**
```
🔍 JwtAuthFilter - 請求路徑: /api/v1/members/me
✅ JwtAuthFilter - 找到 JWT Token: eyJhbGc...
✅ JwtAuthFilter - 解析出 Email: your@email.com
✅ JwtAuthFilter - Token 有效，設置認證
✅ JwtAuthFilter - 認證設置完成，權限: [ROLE_USER]
```

**前端應該顯示：**
- ✅ 個人資料（姓名、Email、手機等）
- ✅ 無 403 錯誤
- ✅ 無簽名錯誤

### 4. 測試其他頁面

依次訪問：
- ✅ 我的點數 → 200 OK
- ✅ 我的票券 → 200 OK
- ✅ 我的訂單 → 200 OK
- ✅ 進場記錄 → 200 OK
- ✅ 購買票券 → 200 OK

---

## 📊 問題解決了嗎？

### ✅ 如果看到這些，問題已解決：

**前端：**
- 個人資料頁面正常顯示
- 點數頁面顯示餘額
- 所有頁面都能正常訪問

**後端 Console：**
- 看到 `✅ Token 有效，設置認證`
- 看到 `✅ 認證設置完成，權限: [ROLE_USER]`

**Network：**
- 所有 API 請求都是 200 OK
- 沒有 403 錯誤

---

### ❌ 如果還有問題

#### 問題 1：還是看到簽名錯誤
**可能原因：** 沒有清除乾淨

**解決：**
```javascript
// 再次執行
localStorage.clear()
sessionStorage.clear()
document.cookie.split(";").forEach(c => {
  document.cookie = c.replace(/^ +/, "").replace(/=.*/, "=;expires=" + new Date().toUTCString() + ";path=/")
})
location.reload()
// 然後重新登入
```

#### 問題 2：登入後立即 403
**可能原因：** 後端還沒完全重啟

**解決：**
1. 確認後端完全重啟
2. 清除前端數據
3. 重新登入

#### 問題 3：其他錯誤
**診斷：**
查看後端 Console 的完整日誌並回報。

---

## 🎉 完成檢查清單

- [ ] 已執行 `localStorage.clear()`
- [ ] 已重新登入
- [ ] 前端 Console 看到「登入成功」
- [ ] 後端 Console 看到「Token 有效」
- [ ] 個人資料頁面正常顯示
- [ ] 點數頁面正常顯示
- [ ] 所有頁面都能訪問
- [ ] 無 403 錯誤
- [ ] 無簽名錯誤

---

**現在就執行上面的一鍵解決腳本！** 🚀

