# 🚀 快速開始指南

## 1️⃣ 安裝依賴

```bash
cd /Users/demo0820/IdeaProjects/Gym_simple/gs_backend/temp_frontend
npm install
```

## 2️⃣ 啟動開發服務器

```bash
npm run dev
```

訪問：http://localhost:5173

## 3️⃣ 後端 API

確保後端已啟動在：http://localhost:8010

## 4️⃣ 測試流程

### 註冊新帳號
1. 訪問 http://localhost:5173/register
2. 填寫資料並註冊

### 登入
1. 訪問 http://localhost:5173/login
2. 使用註冊的帳號登入

### 瀏覽功能
- **首頁**：http://localhost:5173/
- **購買票券**：http://localhost:5173/plans
- **我的票券**：http://localhost:5173/my-tickets
- **我的訂單**：http://localhost:5173/my-orders
- **QR Code**：http://localhost:5173/qr-code
- **我的點數**：http://localhost:5173/points
- **進場記錄**：http://localhost:5173/entry-logs
- **個人資料**：http://localhost:5173/profile

### 管理者功能（需要 ROLE_ADMIN）
- **管理後台**：http://localhost:5173/admin/dashboard

## 5️⃣ 構建生產版本

```bash
npm run build
```

構建結果在 `dist/` 目錄

---

## 📝 注意事項

1. **API Proxy**: 開發環境已配置代理，`/api` 請求會自動轉發到 `http://localhost:8010`
2. **Token**: Token 會自動保存在 localStorage
3. **路由守衛**: 需要登入的頁面會自動檢查並導向登入頁

---

**祝開發順利！** 🎊

