# 🐛 JWT 簽名不匹配問題 - 根本原因找到！

## 🎯 問題根源

### 錯誤訊息
```
❌ JwtAuthFilter - Token 解析失敗: JWT signature does not match locally computed signature
```

### 根本原因

**生成 Token 和驗證 Token 使用了不同的密鑰處理方法！**

#### 生成 Token 時（修復前）
```java
// buildToken() 方法
.signWith(getSigningKeyOrig())  // 使用 jwtSecretKey.getBytes()
```

#### 驗證 Token 時
```java
// extractAllClaims() 方法
.verifyWith((SecretKey) getSigningKeyAfter64())  // 使用 Decoders.BASE64.decode(jwtSecretKey)
```

---

## 🔍 兩種方法的差異

### 方法 1：getSigningKeyOrig()
```java
private Key getSigningKeyOrig() {
    byte[] keyBytes = jwtSecretKey.getBytes();  // 直接轉 UTF-8 字節
    return Keys.hmacShaKeyFor(keyBytes);
}
```

**處理方式：**
- 將字串直接轉換為 UTF-8 編碼的字節數組
- 不進行任何解碼

**例如：** 密鑰 `"hrPk2XUl..."`
- 直接取每個字符的 UTF-8 編碼
- 長度 = 字串字符數

### 方法 2：getSigningKeyAfter64()
```java
private Key getSigningKeyAfter64() {
    byte[] keyBytes = Decoders.BASE64.decode(jwtSecretKey);  // Base64 解碼
    return Keys.hmacShaKeyFor(keyBytes);
}
```

**處理方式：**
- 將字串視為 Base64 編碼的數據
- 先解碼回原始二進制數據

**例如：** 密鑰 `"hrPk2XUl..."`
- 當作 Base64 字串解碼
- 得到原始的 32 字節二進制數據

---

## ✅ 修復方案

### 統一使用 getSigningKeyAfter64()

因為 `application.properties` 中的密鑰是 **Base64 編碼**的：
```properties
jwt.secret-key-32=hrPk2XUlkge+PTr8BO9LH5y897P22Ub40y4zkj1bit8=
                                                           ^^ Base64 結尾符號
```

所以**生成和驗證都應該使用 Base64 解碼**！

#### 修復前（錯誤）
```java
// buildToken()
.signWith(getSigningKeyOrig())  // ❌ 錯誤！直接使用字串字節
```

#### 修復後（正確）
```java
// buildToken()
.signWith(getSigningKeyAfter64())  // ✅ 正確！Base64 解碼後使用
```

---

## 🧪 測試步驟

### 1. 重啟後端（必須！）
```bash
# 停止後端
# 重新啟動
```

### 2. 清除前端舊 Token
```javascript
// 瀏覽器 Console
localStorage.clear()
location.href = '/login'
```

### 3. 重新登入

### 4. 查看後端日誌

**生成 Token 時：**
```
🔨 buildToken - 開始生成 Token
👤 使用者: user@example.com
🔑 使用密鑰: hrPk2XUlkge+PTr8BO9LH5y897P22Ub40y4zkj1bit8=
✅ Token 生成完成
📝 Token 長度: 200
```

**驗證 Token 時：**
```
🔍 extractAllClaims - 開始解析 Token
📝 Token 長度: 200
🔑 密鑰設定: hrPk2XUlkge+PTr8BO9LH5y897P22Ub40y4zkj1bit8=
✅ 簽名密鑰已生成: HmacSHA256
✅ Token 解析成功
📋 Subject: user@example.com
```

### 5. 訪問個人資料

**應該看到：**
```
🔍 JwtAuthFilter - 請求路徑: /api/v1/members/me
✅ JwtAuthFilter - 找到 JWT Token: eyJhbGc...
✅ JwtAuthFilter - Token 有效，設置認證
✅ JwtAuthFilter - 認證設置完成，權限: [ROLE_USER]
```

---

## 📊 為什麼會有這個問題？

### 歷史原因

代碼中有兩種密鑰處理方法：

1. **getSigningKeyOrig()** - 原始方法
   - 假設密鑰是普通字串
   - 直接轉字節使用

2. **getSigningKeyAfter64()** - Base64 方法
   - 假設密鑰是 Base64 編碼
   - 先解碼再使用

### 問題出現

- 之前可能用 `getSigningKeyOrig()` 生成和驗證（一致，沒問題）
- 後來修改代碼，驗證改用 `getSigningKeyAfter64()`
- 但生成還是用 `getSigningKeyOrig()`
- **結果：生成和驗證用不同密鑰 → 簽名不匹配！**

---

## 🔐 JWT 簽名原理

```
Token 生成：
Header.Payload + 密鑰A → HMAC-SHA256 → 簽名A
最終 Token = Header.Payload.簽名A

Token 驗證：
Header.Payload + 密鑰B → HMAC-SHA256 → 簽名B
比對：簽名A == 簽名B？

如果密鑰A ≠ 密鑰B：
→ 簽名A ≠ 簽名B
→ 驗證失敗！
```

### 您的情況

```
生成時：
密鑰A = jwtSecretKey.getBytes()
       = "hrPk2XUl..." 的 UTF-8 字節（44 字節）

驗證時：
密鑰B = Base64.decode("hrPk2XUl...")
       = 解碼後的二進制數據（32 字節）

密鑰A ≠ 密鑰B
→ 簽名不匹配！
```

---

## ✅ 修復後的流程

```
生成時：
密鑰 = Base64.decode("hrPk2XUl...")  ← Base64 解碼
     = [原始 32 字節]

驗證時：
密鑰 = Base64.decode("hrPk2XUl...")  ← Base64 解碼
     = [原始 32 字節]

密鑰相同 → 簽名匹配 → ✅ 驗證成功！
```

---

## 🎯 總結

### 問題
- 生成使用 `getSigningKeyOrig()`（字串 → 字節）
- 驗證使用 `getSigningKeyAfter64()`（Base64 解碼）
- **密鑰不一致 → 簽名不匹配**

### 解決
- 統一使用 `getSigningKeyAfter64()`
- 因為 `application.properties` 的密鑰是 Base64 編碼

### 驗證
- 重啟後端
- 清除舊 Token
- 重新登入
- 所有 API 都應該 200 OK

---

## 📝 修改文件

**文件：** `JwtService.java`

**修改位置：** `buildToken()` 方法

**修改內容：**
```java
// 修復前
.signWith(getSigningKeyOrig())

// 修復後
.signWith(getSigningKeyAfter64())
```

---

**立即執行：重啟後端 → 清除 localStorage → 重新登入！**

**這次絕對能成功！** 🎉

