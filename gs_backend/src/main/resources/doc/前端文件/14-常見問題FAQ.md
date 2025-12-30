# 常見問題 FAQ

## 🔍 認證相關

### Q1: Token 過期後如何自動刷新？

**A:** 使用 Axios 攔截器自動處理：

```javascript
api.interceptors.response.use(
  response => response,
  async error => {
    if (error.response?.status === 401) {
      const refreshToken = localStorage.getItem('refreshToken');
      try {
        const res = await axios.post('/api/v1/auth/refresh', { refreshToken });
        localStorage.setItem('accessToken', res.data.apiData.accessToken);
        localStorage.setItem('refreshToken', res.data.apiData.refreshToken);
        
        // 重試原請求
        error.config.headers.Authorization = `Bearer ${res.data.apiData.accessToken}`;
        return axios(error.config);
      } catch {
        // 刷新失敗，導向登入頁
        localStorage.clear();
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);
```

---

### Q2: 為什麼 Token 刷新後舊的 Token 不能用了？

**A:** 這是 **Token Rotation** 機制，為了安全性：
- 每次刷新都會產生新的 Access Token 和 Refresh Token
- 舊的 Refresh Token 會被撤銷
- 必須儲存新的 Token

```javascript
// ❌ 錯誤做法 - 只儲存 Access Token
localStorage.setItem('accessToken', response.data.apiData.accessToken);

// ✅ 正確做法 - 同時儲存兩個 Token
localStorage.setItem('accessToken', response.data.apiData.accessToken);
localStorage.setItem('refreshToken', response.data.apiData.refreshToken);
```

---

### Q3: 如何判斷使用者是否已登入？

**A:** 檢查 localStorage 中是否有 accessToken：

```javascript
// 簡單檢查
const isLoggedIn = !!localStorage.getItem('accessToken');

// 進階檢查（驗證 Token 是否有效）
const checkAuth = async () => {
  try {
    const response = await api.get('/members/me');
    return response.data.code === 200;
  } catch {
    return false;
  }
};
```

---

## 🎫 訂單與票券相關

### Q4: 建立訂單後如何導向綠界付款？

**A:** 後端會回傳 paymentUrl，直接導向即可：

```javascript
const response = await api.post('/ticket-orders', {
  ticketPlanId: planId,
  pointRedeemed: 50
});

if (response.data.code === 200) {
  const order = response.data.apiData;
  
  // 如果金額為 0，不需要付款
  if (order.amountToPay === 0) {
    alert('訂單建立成功！');
    navigate('/my-tickets');
  } else {
    // 導向綠界付款頁面
    window.location.href = order.paymentUrl;
  }
}
```

---

### Q5: 如何取消訂單？

**A:** 只能取消 PENDING 狀態的訂單：

```javascript
const cancelOrder = async (orderId) => {
  try {
    const response = await api.post(`/ticket-orders/${orderId}/cancel`);
    if (response.data.code === 200) {
      alert('訂單已取消，點數已退還');
      // 重新載入訂單列表
      fetchOrders();
    } else {
      alert(response.data.message);
    }
  } catch (error) {
    alert(error.response?.data?.message || '取消失敗');
  }
};
```

---

### Q6: 點數折抵後，取消訂單會退還點數嗎？

**A:** 會！點數會自動退還到點數帳戶。

---

## 📱 QR Code 相關

### Q7: QR Code 為什麼只有 15 秒有效？

**A:** 為了安全性考量，防止：
- QR Code 被截圖後重複使用
- QR Code 被他人竊取

**使用建議：**
- 到達入口時再產生 QR Code
- 立即出示給掃描器
- 過期後重新產生

---

### Q8: 如何顯示 QR Code？

**A:** 使用 `qrcode.react` 套件：

```bash
npm install qrcode.react
```

```javascript
import QRCode from 'qrcode.react';

function QRDisplay({ token }) {
  return (
    <QRCode 
      value={token}
      size={256}
      level="H"
      includeMargin={true}
    />
  );
}
```

---

### Q9: 產生 QR Code 時出現「無可用票券」錯誤？

**A:** 可能原因：
1. 沒有購買該場域的票券
2. 票券已過期（EXPIRED）
3. 票券已用完（USED_UP）
4. 票券被暫停（INACTIVE）

**解決方法：**
- 前往購買頁面購買新票券
- 檢查票券狀態
- 恢復被暫停的票券

---

## 💰 點數相關

### Q10: 點數從哪裡來？

**A:** 點數來源：
1. **進場回饋** - 離場時根據使用時數自動發放
   - 健身房：每分鐘 0.2 點
   - 游泳池：每分鐘 0.3 點
2. **購票回饋** - 購買票券時發放（依方案）
3. **系統調整** - 管理者手動調整

---

### Q11: 點數可以換現金嗎？

**A:** 目前不支援。點數只能用於：
- 折抵訂單金額
- 未來可能開放兌換商品

---

## 🌐 CORS 與網路相關

### Q12: 為什麼本地開發會出現 CORS 錯誤？

**A:** 後端已設定允許的來源：
- `http://localhost:3000` (React)
- `http://localhost:5173` (Vite)
- `http://localhost:8080` (Vue)

如果使用其他 port，請聯繫後端開發者添加。

**前端暫時解決方法（僅開發環境）：**

Vite 專案 (vite.config.ts)：
```typescript
export default defineConfig({
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8010',
        changeOrigin: true
      }
    }
  }
});
```

---

### Q13: API 回應很慢怎麼辦？

**A:** 可能原因：
1. **資料庫查詢慢** - 檢查是否有索引
2. **網路問題** - 檢查網路連線
3. **後端負載高** - 檢查伺服器狀態

**前端優化：**
```javascript
// 添加 loading 狀態
const [loading, setLoading] = useState(false);

// 設定 timeout
const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000 // 10 秒超時
});
```

---

## 🔐 OAuth 社交登入

### Q14: 如何整合 Google 登入？

**A:** 步驟：

1. **前端引入 Google Sign-In SDK**
```html
<script src="https://accounts.google.com/gsi/client" async defer></script>
```

2. **初始化 Google Sign-In**
```javascript
google.accounts.id.initialize({
  client_id: "YOUR_GOOGLE_CLIENT_ID.apps.googleusercontent.com",
  callback: handleCredentialResponse
});
```

3. **處理回調**
```javascript
function handleCredentialResponse(response) {
  const idToken = response.credential;
  
  // 呼叫後端 API
  api.post('/oauth/google/login', { idToken })
    .then(res => {
      localStorage.setItem('accessToken', res.data.apiData.accessToken);
      localStorage.setItem('refreshToken', res.data.apiData.refreshToken);
      navigate('/');
    });
}
```

完整範例請參考「05-OAuth社交登入API.md」

---

### Q15: 中央點數平台登入與 Google 登入有什麼不同？

**A:** 流程相同，只是 Provider 不同：

| 項目 | Google | 中央點數平台 |
|------|--------|-------------|
| API 端點 | `/oauth/google/login` | `/oauth/central-point/login` |
| Token 類型 | ID Token | Access Token |
| 驗證方式 | Google API | 中央平台 API |

```javascript
// Google 登入
api.post('/oauth/google/login', { 
  idToken: googleIdToken 
});

// 中央點數平台登入
api.post('/oauth/central-point/login', { 
  idToken: centralAccessToken  // 實際是 Access Token
});
```

---

## 📊 分頁與資料查詢

### Q16: 如何處理分頁資料？

**A:** 後端回傳的分頁格式：

```json
{
  "code": 200,
  "data": {
    "content": [...],        // 實際資料
    "totalPages": 5,         // 總頁數
    "totalElements": 100,    // 總筆數
    "number": 0,             // 當前頁碼
    "size": 20,              // 每頁筆數
    "first": true,           // 是否第一頁
    "last": false            // 是否最後一頁
  }
}
```

**前端處理：**
```javascript
const [data, setData] = useState([]);
const [page, setPage] = useState(0);
const [totalPages, setTotalPages] = useState(0);

const fetchData = async () => {
  const response = await api.get('/endpoint', {
    params: { page, size: 20 }
  });
  
  setData(response.data.apiData.content);
  setTotalPages(response.data.apiData.totalPages);
};
```

---

## ⚠️ 錯誤處理

### Q17: 如何統一處理錯誤訊息？

**A:** 建立錯誤處理工具：

```javascript
// utils/errorHandler.js
export function handleApiError(error) {
  const response = error.response?.data;
  
  if (!response) {
    return '網路錯誤，請檢查連線';
  }
  
  // 參數驗證錯誤（400）
  if (response.code === 400 && typeof response.data === 'object') {
    return Object.values(response.data).join('、');
  }
  
  // 其他錯誤直接返回訊息
  return response.message || '未知錯誤';
}

// 使用
import { toast } from 'react-toastify';
import { handleApiError } from '@/utils/errorHandler';

try {
  await api.post('/endpoint', data);
} catch (error) {
  toast.error(handleApiError(error));
}
```

---

### Q18: 參數驗證錯誤如何顯示？

**A:** 後端回傳的參數錯誤格式：

```json
{
  "code": 400,
  "message": "Input validation failed",
  "data": {
    "email": "Email 格式不正確",
    "password": "密碼長度至少 6 個字元"
  }
}
```

**前端顯示：**
```javascript
const [errors, setErrors] = useState({});

try {
  await api.post('/auth/register', formData);
} catch (error) {
  if (error.response?.data?.code === 400) {
    setErrors(error.response.data.apiData);
  }
}

// 在 input 下方顯示錯誤
<input type="email" name="email" />
{errors.email && <span className="error">{errors.email}</span>}
```

---

## 🚀 效能優化

### Q19: 如何避免重複請求？

**A:** 使用 React Query 或自製防抖：

```javascript
// 使用 React Query
import { useQuery } from 'react-query';

function Profile() {
  const { data, isLoading } = useQuery('profile', async () => {
    const res = await api.get('/members/me');
    return res.data.apiData;
  }, {
    staleTime: 5 * 60 * 1000, // 5 分鐘內不重複請求
    cacheTime: 10 * 60 * 1000  // 快取 10 分鐘
  });
}
```

---

### Q20: 如何實作搜尋防抖？

**A:** 使用 lodash debounce：

```javascript
import { debounce } from 'lodash';
import { useMemo } from 'react';

function SearchInput() {
  const [keyword, setKeyword] = useState('');

  const debouncedSearch = useMemo(
    () => debounce(async (value) => {
      const response = await api.get('/search', {
        params: { keyword: value }
      });
      setResults(response.data.apiData);
    }, 500),
    []
  );

  const handleChange = (e) => {
    setKeyword(e.target.value);
    debouncedSearch(e.target.value);
  };

  return <input value={keyword} onChange={handleChange} />;
}
```

---

## 📝 其他常見問題

### Q21: TypeScript 類型定義在哪裡？

**A:** 建議自行建立 `src/types/api.ts`：

```typescript
export interface ApiResponse<T = any> {
  code: number;
  message: string;
  data: T | null;
}

export interface MemberInfo {
  id: number;
  name: string;
  email: string;
  // ...
}

// 更多類型定義...
```

---

### Q22: 如何測試 API？

**A:** 推薦工具：
1. **Postman** - 圖形化介面，方便測試
2. **curl** - 命令列工具
3. **VS Code REST Client** - 編輯器擴充

Postman 範例：
```
POST http://localhost:8010/api/v1/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

---

### Q23: 生產環境部署需要注意什麼？

**A:** 檢查清單：
- ✅ 使用 HTTPS
- ✅ 更新 API_BASE_URL
- ✅ 移除 console.log
- ✅ 啟用錯誤追蹤（Sentry）
- ✅ 設定 CORS 允許的來源
- ✅ Token 儲存使用 HttpOnly Cookie

---

**還有其他問題？**

請參考其他專項文檔或聯繫後端開發團隊。

---

**文檔版本：** v1.0  
**最後更新：** 2025-12-01

