# 綠界 handleCallback 不被觸發 - 完整診斷指南

## 🎯 問題確認

**症狀**: handleCallback 方法**完全沒有被調用**
- Console 沒有任何「🔔 收到綠界回調！」的日誌
- 訂單狀態永遠停留在 PENDING
- 綠界成功頁面和郵件都正常，只有後端沒收到回調

---

## 🔍 診斷步驟

### 步驟 1: 確認後端能否被訪問

**測試健康檢查端點**:
```bash
curl http://localhost:8010/api/v1/payments/health-check
```

**預期回應**:
```
Backend is alive at 2025-12-30T17:30:45.123456
```

**Console 應該顯示**:
```
✅ 健康檢查端點被訪問 - 2025-12-30T17:30:45.123456
```

如果這個端點能訪問，說明**基本連線沒問題**。

---

### 步驟 2: 檢查 SecurityConfig 是否正確放行

確保 `/api/v1/payments/callback` 在放行清單中：

```java
.requestMatchers(
    "/api/v1/payments/callback", // ← 必須在這裡
    // ... 其他路徑
).permitAll()
```

---

### 步驟 3: 檢查 ReturnURL 配置

**application.properties**:
```properties
ecpay.return-url=http://localhost:8010/api/v1/payments/callback
```

**問題分析**:
- ❌ `localhost` 只能本機訪問，綠界伺服器無法訪問
- ❌ 綠界是在網際網路上，無法訪問 `localhost`
- ⚠️ 綠界測試環境**仍然會嘗試**發送回調，但會失敗無聲息

---

### 步驟 4: 驗證綠界是否嘗試過回調

**檢查 Web 伺服器日誌**（如果有）:
- 查看是否有來自綠界 IP 的 POST 請求到 `/api/v1/payments/callback`
- 如果沒有，說明綠界根本沒有嘗試發送回調

**檢查綠界後台**:
- 登入綠界商家後台
- 查看「交易明細」或「回調記錄」
- 看是否有「回調失敗」、「連線超時」之類的記錄

---

## 💡 根本原因

### 最可能的原因：localhost 無法被外部訪問

綠界伺服器位於網際網路上，無法訪問你本機的 `localhost:8010`。

這就像你給朋友說「來我家，地址是 localhost」一樣，朋友無法找到你。

---

## ✅ 解決方案

### 方案 1: 使用 ngrok（推薦開發環境）⭐

#### 為什麼需要 ngrok？

ngrok 會為你的本機創建一個**公開的 URL**，綠界可以訪問。

```
ngrok: https://abc123.ngrok.io
  ↓
你的本機: localhost:8010
```

#### 步驟

```bash
# 1. 安裝 ngrok
brew install ngrok

# 2. 免費帳戶（可選，但推薦）
# 訪問 https://ngrok.com 註冊免費帳戶

# 3. 授權（如果有帳戶）
ngrok config add-authtoken YOUR_AUTH_TOKEN

# 4. 暴露本機 8010 端口
ngrok http 8010

# 會看到：
# Forwarding     https://abc123.ngrok.io -> http://localhost:8010
```

#### 修改配置

**application.properties**:
```properties
ecpay.return-url=https://abc123.ngrok.io/api/v1/payments/callback
ecpay.client-back-url=http://localhost:5174/payment/result
```

**重點**:
- ReturnURL 改為 ngrok 公開 URL（綠界用）
- ClientBackURL 保持 localhost（前端用）

#### 重啟並測試

```bash
# 重啟後端
# 重新進行購買和付款流程

# 觀察 Console，應該會看到：
# 🔔 【重要】收到綠界回調！
```

---

### 方案 2: 部署到公開伺服器（生產環境）

將後端部署到有公開 IP 或域名的伺服器：
- AWS EC2
- Heroku
- Railway
- Render
- 或自己的伺服器

然後設定：
```properties
ecpay.return-url=https://your-domain.com/api/v1/payments/callback
```

---

## 📊 完整的回調流程

```
1. 用戶在綠界完成付款
   ↓
2. 綠界立即 Redirect 用戶（前端）
   → ClientBackURL: http://localhost:5174/payment/result?orderId=5
   ↓
3. 綠界異步 POST 回調（後端）
   → ReturnURL: https://abc123.ngrok.io/api/v1/payments/callback
   ↓
4. handleCallback 被調用 ✅
   → 驗證簽章
   → 更新訂單為 PAID
   → 生成票券
   → 發放點數
```

---

## 🧪 快速測試

### 使用 ngrok 後，測試回調

```bash
# 在另一個終端，模擬綠界發送回調
curl -X POST \
  http://localhost:8010/api/v1/payments/callback \
  -d "MerchantTradeNo=5T1735531234567&RtnCode=1&TradeDate=2025/12/30 17:30:00"

# 預期 Console 輸出：
# 🔔 【重要】收到綠界回調！
```

---

## 🎯 立即檢查清單

- [ ] 檢查 `application.properties` 中的 `ecpay.return-url`
- [ ] 確認 SecurityConfig 中 `/api/v1/payments/callback` 被放行
- [ ] 確認後端能被訪問（測試健康檢查端點）
- [ ] 驗證 Console 是否有任何 callback 相關的日誌
- [ ] 檢查綠界後台是否有回調失敗記錄

---

## 📝 下一步行動

### 立即行動（確認問題）

1. **重啟後端**
2. **測試健康檢查**:
   ```bash
   curl http://localhost:801010/api/v1/payments/health-check
   ```
3. **進行購買測試**
4. **觀察 Console**：是否有「🔔 收到綠界回調！」

### 長期解決（修復問題）

1. **安裝 ngrok**
2. **暴露本機**:
   ```bash
   ngrok http 8010
   ```
3. **獲得公開 URL**（如 `https://abc123.ngrok.io`）
4. **修改 application.properties**:
   ```properties
   ecpay.return-url=https://abc123.ngrok.io/api/v1/payments/callback
   ```
5. **重啟後端**
6. **重新測試購買流程**

---

## ⚠️ 重要

綠界的 Server 端回調**無法訪問 localhost**。

這不是代碼問題，而是**網路可達性問題**。

使用 ngrok 或部署到公開伺服器是唯一的解決方案。

---

**現在請先測試健康檢查端點，確認問題的根源！** 🚀

```bash
curl http://localhost:801010/api/v1/payments/health-check
```

