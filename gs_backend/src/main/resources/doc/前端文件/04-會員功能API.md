# 會員功能 API
**最後更新：** 2025-12-01
**文檔版本：** v1.0  

---

   - 成功/失敗 Toast 提示
   - 表單驗證提示
   - 顯示 loading 狀態
4. **使用者體驗**

   - 網路錯誤友善提示
   - 400 錯誤顯示具體欄位錯誤
   - 401 錯誤自動刷新 Token 或導向登入頁
3. **錯誤處理**

   - 登出後必須清除所有 Token
   - Refresh Token 建議使用 HttpOnly Cookie
   - Access Token 儲存在 localStorage
2. **Token 管理**

   - 密碼至少 6 個字元
   - 使用 HTTPS 傳輸
   - 前端不應儲存明文密碼
1. **密碼安全**

## ⚠️ 注意事項

---

```
}
  alert(error.message);
} catch (error) {
  await logout();
  // 3. 登出
  
  // ...
  // 2. 使用服務
  
  console.log('登入成功', loginResult);
  const loginResult = await login('user@example.com', 'password123');
  // 1. 登入
try {
```typescript

### 2. 登入 → 使用服務 → 登出

```
}
  // 3. 使用其他服務...
  
  console.log('個人資料', profile);
  const profile = await getProfile();
  // 2. 取得個人資料
  
  console.log('歡迎', registerResult.name);
  // 註冊成功，Token 已自動儲存
if (registerResult) {

});
  password: 'password123'
  email: 'user@example.com',
  phone: '0912345678',
  name: '張三',
const registerResult = await register({
// 1. 註冊
```typescript

### 1. 註冊 → 登入 → 使用服務

## 📝 完整使用流程

---

```
}
  return { profile, loading };

  }, []);
    });
      setLoading(false);
      setProfile(data);
    getProfile().then(data => {
  useEffect(() => {

  const [loading, setLoading] = useState(true);
  const [profile, setProfile] = useState<MemberInfo | null>(null);
function useProfile() {

import { useState, useEffect } from 'react';
// React Hook 範例

};
  }
    return null;
    console.error('取得個人資料失敗', error);
  } catch (error) {
    return null;
    }
      return response.data.apiData;
    if (response.data.code === 200) {
    
    const response = await api.get<ApiResponse<MemberInfo>>('/members/me');
  try {
const getProfile = async (): Promise<MemberInfo | null> => {

}
  updatedTime: string;
  createdTime: string;
  role: string;
  email: string;
  phone: string;
  name: string;
  id: number;
interface MemberInfo {
```typescript

### 前端範例

```
}
  "data": null
  "message": "Token 已過期，請重新登入",
  "code": 401,
{
```json
#### 401 - 未登入或 Token 無效

### 錯誤回應

```
}
  }
    "updatedTime": "2025-01-15T10:30:00"
    "createdTime": "2025-01-15T10:30:00",
    "role": "ROLE_USER",
    "email": "user@example.com",
    "phone": "0912345678",
    "name": "張三",
    "id": 123,
  "data": {
  "message": "Success",
  "code": 200,
{
```json

### 成功回應 (200)

```
Authorization: Bearer {accessToken}
GET /api/v1/members/me
```http

### 請求

## 5️⃣ 查詢個人資料

---

```
};
  }
    window.location.href = '/login';
    localStorage.clear();
    // 無論成功或失敗，都清除本地 Token
  } finally {
    console.error('登出請求失敗', error);
  } catch (error) {
    await api.post('/auth/logout', { refreshToken });
  try {
  
  const refreshToken = localStorage.getItem('refreshToken');
const logout = async () => {
```typescript

### 前端範例

```
}
  "data": null
  "message": "Success",
  "code": 200,
{
```json

### 成功回應 (200)

| refreshToken | string | ✅ | Refresh Token |
|------|------|------|------|
| 參數 | 類型 | 必填 | 說明 |

### 參數說明

```
}
  "refreshToken": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
{

Content-Type: application/json
POST /api/v1/auth/logout
```http

### 請求

## 4️⃣ 登出

---

通常在 Axios 攔截器中自動處理，參考「02-認證機制.md」

### 前端範例

```
}
  "data": null
  "message": "Token 已過期，請重新登入",
  "code": 401,
{
```json
#### 401 - Refresh Token 已過期

```
}
  "data": null
  "message": "Token 已被撤銷，請重新登入",
  "code": 401,
{
```json
#### 401 - Refresh Token 已被撤銷

```
}
  "data": null
  "message": "無效的 Refresh Token",
  "code": 401,
{
```json
#### 401 - Refresh Token 無效

### 錯誤回應

```
}
  }
    "role": "ROLE_USER"
    "name": "張三",
    "memberId": 123,
    "refreshToken": "新的RefreshToken",
    "accessToken": "新的AccessToken",
  "data": {
  "message": "Success",
  "code": 200,
{
```json

### 成功回應 (200)

| refreshToken | string | ✅ | Refresh Token |
|------|------|------|------|
| 參數 | 類型 | 必填 | 說明 |

### 參數說明

```
}
  "refreshToken": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
{

Content-Type: application/json
POST /api/v1/auth/refresh
```http

### 請求

## 3️⃣ 刷新 Token

---

```
};
  }
    throw new Error(message);
    const message = error.response?.data?.message || '登入失敗';
  } catch (error: any) {
    }
      return response.data.apiData;
      
      localStorage.setItem('userRole', role);
      localStorage.setItem('userName', name);
      // 儲存使用者資訊（可選）
      
      localStorage.setItem('refreshToken', refreshToken);
      localStorage.setItem('accessToken', accessToken);
      // 儲存 Token
      
      const { accessToken, refreshToken, name, role } = response.data.apiData;
    if (response.data.code === 200) {
    
    );
      { email, password }
      '/auth/login',
    const response = await api.post<ApiResponse<AuthResult>>(
  try {
const login = async (email: string, password: string) => {
```typescript

### 前端範例

```
}
  "data": null
  "message": "帳號已被停用，請聯繫客服",
  "code": 401,
{
```json
#### 401 - 帳號已被停用

```
}
  "data": null
  "message": "信箱:user@example.com 尚未註冊",
  "code": 401,
{
```json
#### 401 - Email 尚未註冊

```
}
  "data": null
  "message": "帳號或密碼錯誤",
  "code": 401,
{
```json
#### 401 - 帳號或密碼錯誤

### 錯誤回應

```
}
  }
    "role": "ROLE_USER"
    "name": "張三",
    "memberId": 123,
    "refreshToken": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "data": {
  "message": "Success",
  "code": 200,
{
```json

### 成功回應 (200)

| password | string | ✅ | 密碼 |
| email | string | ✅ | Email |
|------|------|------|------|
| 參數 | 類型 | 必填 | 說明 |

### 參數說明

```
}
  "password": "password123"
  "email": "user@example.com",
{

Content-Type: application/json
POST /api/v1/auth/login
```http

### 請求

## 2️⃣ 登入

---

```
};
  }
    return null;
    }
      }
        alert(error.response.data.message);
      } else {
        alert(Object.values(errors).join('\n'));
      if (typeof errors === 'object') {
      const errors = error.response.data.apiData;
    if (error.response?.data?.code === 400) {
    // 處理驗證錯誤
  } catch (error: any) {
    }
      return null;
      alert(response.data.message);
    } else {
      return response.data.apiData;
      localStorage.setItem('refreshToken', refreshToken);
      localStorage.setItem('accessToken', accessToken);
      const { accessToken, refreshToken } = response.data.apiData;
    if (response.data.code === 200) {
    
    );
      data
      '/auth/register',
    const response = await api.post<ApiResponse<AuthResult>>(
  try {
const register = async (data: RegisterRequest): Promise<AuthResult | null> => {

}
  role: string;
  name: string;
  memberId: number;
  refreshToken: string;
  accessToken: string;
interface AuthResult {

}
  password: string;
  email: string;
  phone: string;
  name: string;
interface RegisterRequest {

import api from '@/utils/request';
```typescript

### 前端範例

```
}
  "data": null
  "message": "此號碼已註冊過！",
  "code": 400,
{
```json
#### 400 - 手機號碼已註冊

```
}
  "data": null
  "message": "此信箱已註冊過！",
  "code": 400,
{
```json
#### 400 - Email 已註冊

```
}
  }
    "password": "密碼長度至少 6 個字元"
    "email": "Email 格式不正確",
  "data": {
  "message": "Input validation failed",
  "code": 400,
{
```json
#### 400 - 參數驗證失敗

### 錯誤回應

```
}
  }
    "role": "ROLE_USER"
    "name": "張三",
    "memberId": 123,
    "refreshToken": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "data": {
  "message": "Success",
  "code": 200,
{
```json

### 成功回應 (200)

| password | string | ✅ | 密碼（至少 6 個字元） |
| email | string | ✅ | Email（需有效格式） |
| phone | string | ✅ | 手機號碼（台灣格式） |
| name | string | ✅ | 會員姓名 |
|------|------|------|------|
| 參數 | 類型 | 必填 | 說明 |

### 參數說明

```
}
  "password": "password123"
  "email": "user@example.com",
  "phone": "0912345678",
  "name": "張三",
{

Content-Type: application/json
POST /api/v1/auth/register
```http

### 請求

## 1️⃣ 註冊

---

| GET | `/members/me` | 查詢個人資料 | 需登入 |
| POST | `/auth/logout` | 會員登出 | 需登入 |
| POST | `/auth/refresh` | 刷新 Token | 公開 |
| POST | `/auth/login` | 會員登入 | 公開 |
| POST | `/auth/register` | 註冊新會員 | 公開 |
|------|------|------|------|
| 方法 | 端點 | 說明 | 權限 |

## 📋 API 清單


