# 運動中心系統 - 前端對接文檔總覽
**維護者：** GitHub Copilot
**最後更新：** 2025-12-01  
**文檔版本：** v1.0  

---

- **API Base URL (生產)：** `https://your-domain.com/api/v1`
- **API Base URL (開發)：** `http://localhost:8010/api/v1`
- **後端 API 文檔位置：** `/Users/demo0820/IdeaProjects/Gym_simple/gs_backend/src/main/resources/doc/`

## 📞 技術支援

---

4. 常見問題 FAQ
3. 各功能模組 API
2. 認證機制（Token 刷新機制）
1. API 總覽（快速瀏覽）
### 進階開發者

5. 前端整合範例
4. 會員功能 API
3. 統一回應格式
2. 認證機制
1. API 總覽
### 初學者

## 🎯 推薦閱讀順序

---

- `http://localhost:8080` (Vue)
- `http://localhost:5173` (Vite)
- `http://localhost:3000` (React)
後端已設定 CORS，允許以下來源：
### 4. CORS 設定

- Refresh Token 可選擇儲存在 HttpOnly Cookie（更安全）
- Access Token 儲存在 localStorage
- Refresh Token 有效期：7 天
- Access Token 有效期：10 分鐘
### 3. Token 管理

```
}
  "data": null
  "message": "錯誤訊息",
  "code": 400,
{
```json
### 2. 錯誤處理

```
}
  "data": { ... }
  "message": "Success",
  "code": 200,
{
```json
所有 API 回應都遵循統一格式：
### 1. 統一回應格式

## 📋 重要提醒

---

```
};
  return response.data.apiData;
  const response = await api.get('/ticket-plans');
const getTicketPlans = async () => {
// 查詢可購買方案

};
  return response.data.apiData;
  const response = await api.get('/members/me');
const getProfile = async () => {
// 查詢個人資料

};
  }
    return response.data.apiData;
    localStorage.setItem('refreshToken', refreshToken);
    localStorage.setItem('accessToken', accessToken);
    const { accessToken, refreshToken } = response.data.apiData;
  if (response.data.code === 200) {
  
  });
    password
    email,
  const response = await api.post('/auth/login', {
const login = async (email, password) => {
// 登入
```javascript
### 2. 基礎使用範例

```
export default api;

);
  }
    return Promise.reject(error);
    }
      }
        }
          window.location.href = '/login';
          localStorage.clear();
          // 刷新失敗，導向登入頁
        } catch (refreshError) {
          return axios(error.config);
          error.config.headers.Authorization = `Bearer ${res.data.apiData.accessToken}`;
          // 重試原請求
          
          localStorage.setItem('refreshToken', res.data.apiData.refreshToken);
          localStorage.setItem('accessToken', res.data.apiData.accessToken);
          });
            refreshToken
          const res = await axios.post(`${API_BASE_URL}/auth/refresh`, {
        try {
      if (refreshToken) {
      const refreshToken = localStorage.getItem('refreshToken');
    if (error.response?.status === 401) {
    // Token 過期，嘗試刷新
  async error => {
  response => response,
api.interceptors.response.use(
// 回應攔截器 - 統一錯誤處理

);
  error => Promise.reject(error)
  },
    return config;
    }
      config.headers.Authorization = `Bearer ${token}`;
    if (token) {
    const token = localStorage.getItem('accessToken');
  config => {
api.interceptors.request.use(
// 請求攔截器 - 自動添加 JWT Token

});
  }
    'Content-Type': 'application/json'
  headers: {
  timeout: 10000,
  baseURL: API_BASE_URL,
const api = axios.create({

import axios from 'axios';
// Axios 設定範例

const API_BASE_URL = 'http://localhost:8010/api/v1';
// API 基礎 URL
```javascript
### 1. 基礎設定

## 🚀 快速開始

---

- **[測試流程](./15-測試流程.md)** - 完整業務流程測試
- **[常見問題 FAQ](./14-常見問題FAQ.md)** - 常見錯誤處理
- **[前端整合範例](./13-前端整合範例.md)** - 完整的前端代碼範例
### 4. 實戰指南

- **[管理者 API](./12-管理者API.md)** - 票券方案、會員管理、回饋比率
### 3. 管理者功能

- **[進場記錄 API](./11-進場記錄API.md)** - 查詢進場記錄
- **[點數系統 API](./10-點數系統API.md)** - 點數查詢、異動記錄
- **[QR Code 進出場 API](./09-QRCode進出場API.md)** - 產生 QR Code
- **[票券管理 API](./08-票券管理API.md)** - 我的票券、暫停、恢復
- **[訂單管理 API](./07-訂單管理API.md)** - 建立、查詢、取消訂單
- **[票券方案 API](./06-票券方案API.md)** - 查詢可購買方案
- **[OAuth 社交登入 API](./05-OAuth社交登入API.md)** - Google、中央點數平台登入
- **[會員功能 API](./04-會員功能API.md)** - 註冊、登入、個人資料
### 2. 功能模組

- **[統一回應格式](./03-統一回應格式.md)** - ApiResponse 結構說明
- **[認證機制](./02-認證機制.md)** - JWT Token、Refresh Token 使用說明
- **[API 總覽](./01-API總覽.md)** - 所有 API 端點清單
### 1. 核心文檔

本資料夾包含完整的前端對接文檔，按功能模組分類：

## 📚 文檔目錄


