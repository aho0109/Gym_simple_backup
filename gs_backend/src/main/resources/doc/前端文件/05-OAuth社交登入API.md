# OAuth 社交登入 API

## 📋 支援的 OAuth Provider

| Provider | 說明 | 端點前綴 |
|----------|------|---------|
| Google | Google OAuth 2.0 | `/oauth/google` |
| 中央點數平台 | 自建 OAuth 系統 | `/oauth/central-point` |

---

## 🎯 Google OAuth 登入

### 1️⃣ Google OAuth 登入

#### 前端整合 Google Sign-In

**步驟 1：引入 Google Sign-In SDK**

```html
<script src="https://accounts.google.com/gsi/client" async defer></script>
```

**步驟 2：初始化**

```javascript
window.onload = function () {
  google.accounts.id.initialize({
    client_id: "YOUR_GOOGLE_CLIENT_ID.apps.googleusercontent.com",
    callback: handleCredentialResponse
  });
  
  google.accounts.id.renderButton(
    document.getElementById("googleSignInButton"),
    { 
      theme: "outline", 
      size: "large",
      text: "signin_with",
      locale: "zh_TW"
    }
  );
};
```

**步驟 3：處理回調**

```javascript
function handleCredentialResponse(response) {
  const idToken = response.credential;
  
  // 呼叫後端 API
  fetch('http://localhost:8010/api/v1/oauth/google/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ idToken: idToken })
  })
  .then(res => res.json())
  .then(data => {
    if (data.code === 200) {
      // 儲存 Token
      localStorage.setItem('accessToken', data.apiData.accessToken);
      localStorage.setItem('refreshToken', data.apiData.refreshToken);
      
      // 導向首頁
      window.location.href = '/';
    } else {
      alert(data.message);
    }
  })
  .catch(err => {
    console.error('登入失敗', err);
    alert('登入失敗，請稍後再試');
  });
}
```

#### 後端 API

**請求**

```http
POST /api/v1/oauth/google/login
Content-Type: application/json

{
  "idToken": "eyJhbGciOiJSUzI1NiIsImtpZCI6IjFkYzBm..."
}
```

**參數說明**

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| idToken | string | ✅ | Google ID Token |

**成功回應 (200)**

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "memberId": 123,
    "name": "張三",
    "role": "ROLE_USER"
  }
}
```

**錯誤回應**

```json
{
  "code": 400,
  "message": "Google Token 驗證失敗",
  "data": null
}
```

```json
{
  "code": 400,
  "message": "此 Email 已被註冊，請使用帳號綁定功能",
  "data": null
}
```

---

### 2️⃣ 綁定 Google 帳號

適用場景：已有運動中心帳號，想綁定 Google 帳號以便使用 Google 登入。

**請求**

```http
POST /api/v1/oauth/google/bind
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "idToken": "eyJhbGciOiJSUzI1NiIsImtpZCI6IjFkYzBm..."
}
```

**參數說明**

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| idToken | string | ✅ | Google ID Token |

**成功回應 (200)**

```json
{
  "code": 200,
  "message": "Success",
  "data": "Google 帳號綁定成功"
}
```

**錯誤回應**

```json
{
  "code": 400,
  "message": "此 Google 帳號已被其他會員綁定",
  "data": null
}
```

```json
{
  "code": 400,
  "message": "此會員已綁定 Google 帳號，請先解綁",
  "data": null
}
```

**前端範例**

```typescript
const bindGoogleAccount = async (idToken: string) => {
  try {
    const response = await api.post('/oauth/google/bind', { idToken });
    
    if (response.data.code === 200) {
      alert('Google 帳號綁定成功！');
      return true;
    } else {
      alert(response.data.message);
      return false;
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '綁定失敗');
    return false;
  }
};
```

---

### 3️⃣ 解綁 Google 帳號

**請求**

```http
POST /api/v1/oauth/google/unbind
Authorization: Bearer {accessToken}
```

**成功回應 (200)**

```json
{
  "code": 200,
  "message": "Success",
  "data": "Google 帳號解綁成功"
}
```

**錯誤回應**

```json
{
  "code": 400,
  "message": "尚未綁定 Google 帳號",
  "data": null
}
```

```json
{
  "code": 400,
  "message": "請先設定密碼後再解綁 Google 帳號",
  "data": null
}
```

**前端範例**

```typescript
const unbindGoogleAccount = async () => {
  if (!confirm('確定要解綁 Google 帳號嗎？')) {
    return;
  }
  
  try {
    const response = await api.post('/oauth/google/unbind');
    
    if (response.data.code === 200) {
      alert('Google 帳號已解綁');
      return true;
    } else {
      alert(response.data.message);
      return false;
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '解綁失敗');
    return false;
  }
};
```

---

## 🏢 中央點數平台 OAuth 登入

### 1️⃣ 中央點數平台 OAuth 登入

**流程說明：**
1. 前端導向中央點數平台登入頁面
2. 使用者登入後，中央點數平台回傳 Access Token
3. 前端使用該 Access Token 呼叫運動中心 API
4. 運動中心後端驗證 Token 並取得使用者資訊
5. 自動註冊或登入運動中心

**請求**

```http
POST /api/v1/oauth/central-point/login
Content-Type: application/json

{
  "idToken": "central-point-access-token-xxx"
}
```

**參數說明**

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| idToken | string | ✅ | 中央點數平台的 Access Token |

**成功回應 (200)**

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "memberId": 123,
    "name": "張三",
    "role": "ROLE_USER"
  }
}
```

**錯誤回應**

```json
{
  "code": 400,
  "message": "中央點數平台 Token 驗證失敗",
  "data": null
}
```

```json
{
  "code": 500,
  "message": "無法連接中央點數平台，請稍後再試",
  "data": null
}
```

**前端範例**

```typescript
// 假設已從中央點數平台取得 Access Token
const centralPointToken = getCentralPointToken();

const loginWithCentralPoint = async (accessToken: string) => {
  try {
    const response = await api.post('/oauth/central-point/login', {
      idToken: accessToken
    });
    
    if (response.data.code === 200) {
      // 儲存運動中心的 Token
      localStorage.setItem('accessToken', response.data.apiData.accessToken);
      localStorage.setItem('refreshToken', response.data.apiData.refreshToken);
      
      // 導向首頁
      window.location.href = '/';
    } else {
      alert(response.data.message);
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '登入失敗');
  }
};
```

---

### 2️⃣ 綁定中央點數平台帳號

**請求**

```http
POST /api/v1/oauth/central-point/bind
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "idToken": "central-point-access-token-xxx"
}
```

**成功回應 (200)**

```json
{
  "code": 200,
  "message": "Success",
  "data": "中央點數平台帳號綁定成功"
}
```

**錯誤回應**

```json
{
  "code": 400,
  "message": "此中央點數平台帳號已被其他會員綁定",
  "data": null
}
```

---

### 3️⃣ 解綁中央點數平台帳號

**請求**

```http
POST /api/v1/oauth/central-point/unbind
Authorization: Bearer {accessToken}
```

**成功回應 (200)**

```json
{
  "code": 200,
  "message": "Success",
  "data": "中央點數平台帳號解綁成功"
}
```

---

## 🎨 完整 React 組件範例

### Google 登入按鈕組件

```typescript
import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '@/utils/request';

declare global {
  interface Window {
    google: any;
  }
}

export default function GoogleLoginButton() {
  const navigate = useNavigate();

  useEffect(() => {
    // 載入 Google SDK
    const script = document.createElement('script');
    script.src = 'https://accounts.google.com/gsi/client';
    script.async = true;
    script.defer = true;
    document.body.appendChild(script);

    script.onload = () => {
      window.google.accounts.id.initialize({
        client_id: import.meta.env.VITE_GOOGLE_CLIENT_ID,
        callback: handleCredentialResponse
      });

      window.google.accounts.id.renderButton(
        document.getElementById('googleSignInDiv'),
        { 
          theme: 'outline', 
          size: 'large',
          text: 'signin_with',
          locale: 'zh_TW'
        }
      );
    };

    return () => {
      document.body.removeChild(script);
    };
  }, []);

  const handleCredentialResponse = async (response: any) => {
    try {
      const res = await api.post('/oauth/google/login', {
        idToken: response.credential
      });

      if (res.data.code === 200) {
        localStorage.setItem('accessToken', res.data.apiData.accessToken);
        localStorage.setItem('refreshToken', res.data.apiData.refreshToken);
        navigate('/');
      } else {
        alert(res.data.message);
      }
    } catch (error: any) {
      alert(error.response?.data?.message || 'Google 登入失敗');
    }
  };

  return <div id="googleSignInDiv"></div>;
}
```

### 帳號設定頁面（綁定/解綁）

```typescript
import { useState, useEffect } from 'react';
import api from '@/utils/request';

export default function AccountSettings() {
  const [hasGoogleBinding, setHasGoogleBinding] = useState(false);
  const [hasCentralBinding, setHasCentralBinding] = useState(false);

  useEffect(() => {
    checkBindings();
  }, []);

  const checkBindings = async () => {
    // 這裡需要後端提供查詢綁定狀態的 API
    // 暫時省略
  };

  const handleGoogleBind = () => {
    // 初始化 Google Sign-In 並取得 ID Token
    window.google.accounts.id.initialize({
      client_id: import.meta.env.VITE_GOOGLE_CLIENT_ID,
      callback: async (response: any) => {
        const result = await api.post('/oauth/google/bind', {
          idToken: response.credential
        });
        
        if (result.data.code === 200) {
          alert('Google 帳號綁定成功！');
          setHasGoogleBinding(true);
        }
      }
    });
    
    window.google.accounts.id.prompt();
  };

  const handleGoogleUnbind = async () => {
    if (!confirm('確定要解綁 Google 帳號嗎？')) return;
    
    const response = await api.post('/oauth/google/unbind');
    if (response.data.code === 200) {
      alert('已解綁 Google 帳號');
      setHasGoogleBinding(false);
    }
  };

  return (
    <div className="account-settings">
      <h2>帳號綁定設定</h2>
      
      <div className="binding-item">
        <h3>Google 帳號</h3>
        {hasGoogleBinding ? (
          <button onClick={handleGoogleUnbind}>解除綁定</button>
        ) : (
          <button onClick={handleGoogleBind}>綁定 Google 帳號</button>
        )}
      </div>

      <div className="binding-item">
        <h3>中央點數平台</h3>
        {hasCentralBinding ? (
          <button onClick={() => handleCentralUnbind()}>解除綁定</button>
        ) : (
          <button onClick={() => handleCentralBind()}>綁定中央點數平台</button>
        )}
      </div>
    </div>
  );
}
```

---

## ⚠️ 重要注意事項

### 1. Google OAuth 設定

需要在 Google Cloud Console 設定：
- **已授權的 JavaScript 來源：**
  - `http://localhost:3000`
  - `http://localhost:5173`
  - `https://your-domain.com`

### 2. 中央點數平台整合

需要確認中央點數平台提供的 API：
- 使用者資訊 API (`GET /api/v1/oauth/user-info`)
- Access Token 格式
- Token 有效期

### 3. 安全性

- ✅ ID Token 必須在**後端驗證**
- ✅ 不要信任前端傳來的使用者資訊
- ✅ 使用 HTTPS 傳輸
- ✅ Token 不要儲存在 URL 或 console.log

### 4. 使用者體驗

- OAuth 登入失敗時，提供明確的錯誤訊息
- 綁定前檢查是否已綁定
- 解綁前確認使用者有設定密碼
- 提供「忘記密碼」功能

---

**文檔版本：** v1.0  
**最後更新：** 2025-12-01

