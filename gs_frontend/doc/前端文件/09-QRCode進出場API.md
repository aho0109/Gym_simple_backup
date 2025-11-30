# QR Code 進出場 API

## 📋 API 清單

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| POST | `/qr/generate` | 產生 QR Code | 需登入 |
| POST | `/scanner/scan-entry` | 掃描器進場 | 掃描器 |
| POST | `/scanner/scan-exit` | 掃描器離場 | 掃描器 |

---

## 1️⃣ 產生 QR Code

### 功能說明

- QR Code 有效期：**15 秒**
- 一次性使用（使用後即失效）
- 必須有對應場域的可用票券（ACTIVE 狀態）
- 用於進場和離場

### 請求

```http
POST /api/v1/qr/generate
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "facility": "GYM"
}
```

### 參數說明

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| facility | string | ✅ | 場域類型（GYM 或 SWIM） |

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "token": "qr_abc123def456ghi789jkl",
    "facility": "GYM",
    "expireTime": "2025-12-01T10:00:15",
    "createdTime": "2025-12-01T10:00:00"
  }
}
```

### 回應欄位說明

| 欄位 | 類型 | 說明 |
|------|------|------|
| token | string | QR Code Token（用於顯示 QR Code） |
| facility | string | 場域類型 |
| expireTime | string | 過期時間（15 秒後） |
| createdTime | string | 建立時間 |

### 錯誤回應

#### 400 - 無可用票券
```json
{
  "code": 400,
  "message": "無可用的健身房票券",
  "data": null
}
```

**可能原因：**
- 沒有購買該場域的票券
- 票券狀態為 INACTIVE（已暫停）
- 票券已過期（EXPIRED）
- 票券已用完（USED_UP）

#### 400 - 無效的場域類型
```json
{
  "code": 400,
  "message": "無效的場域類型，只能是 GYM 或 SWIM",
  "data": null
}
```

---

## 2️⃣ 掃描器進場

### 功能說明

- 驗證 QR Code 有效性
- 檢查票券狀態
- 防止重複進場
- 建立進場記錄

### 請求

```http
POST /api/v1/scanner/scan-entry
Content-Type: application/json

{
  "scannerId": "gym_entry_001",
  "qrToken": "qr_abc123def456ghi789jkl"
}
```

### 參數說明

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| scannerId | string | ✅ | 掃描器 ID（健身房進場：gym_entry_001） |
| qrToken | string | ✅ | QR Code Token |

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "success": true,
    "message": "進場成功",
    "memberName": "張三",
    "ticketTitle": "健身房月票",
    "remainingDays": 25,
    "entryTime": "2025-12-01T10:00:30"
  }
}
```

### 回應欄位說明

| 欄位 | 類型 | 說明 |
|------|------|------|
| success | boolean | 是否成功 |
| message | string | 訊息 |
| memberName | string | 會員姓名 |
| ticketTitle | string | 票券名稱 |
| remainingDays | number | 票券剩餘天數 |
| entryTime | string | 進場時間 |

### 錯誤回應

#### 400 - QR Code 無效或過期
```json
{
  "code": 400,
  "message": "QR Code 無效或已過期",
  "data": null
}
```

#### 400 - QR Code 已使用
```json
{
  "code": 400,
  "message": "此 QR Code 已被使用",
  "data": null
}
```

#### 400 - 票券不可用
```json
{
  "code": 400,
  "message": "票券已過期或不可用",
  "data": null
}
```

#### 400 - 尚未離場
```json
{
  "code": 400,
  "message": "請先完成離場程序",
  "data": null
}
```

**說明：** 同一張票券必須完成「進場 → 離場」流程後才能再次進場

---

## 3️⃣ 掃描器離場

### 功能說明

- 驗證 QR Code
- 計算使用時數
- 計算並發放回饋點數
- 更新進場記錄

### 請求

```http
POST /api/v1/scanner/scan-exit
Content-Type: application/json

{
  "scannerId": "gym_exit_001",
  "qrToken": "qr_abc123def456ghi789jkl"
}
```

### 參數說明

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| scannerId | string | ✅ | 掃描器 ID（健身房離場：gym_exit_001） |
| qrToken | string | ✅ | QR Code Token（與進場時相同） |

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "success": true,
    "message": "離場成功",
    "memberName": "張三",
    "usageDuration": 120,
    "pointsEarned": 24,
    "exitTime": "2025-12-01T12:00:30"
  }
}
```

### 回應欄位說明

| 欄位 | 類型 | 說明 |
|------|------|------|
| success | boolean | 是否成功 |
| message | string | 訊息 |
| memberName | string | 會員姓名 |
| usageDuration | number | 使用時數（分鐘） |
| pointsEarned | number | 獲得點數 |
| exitTime | string | 離場時間 |

### 點數計算規則

| 場域 | 每分鐘點數 | 範例 |
|------|-----------|------|
| 健身房（GYM） | 0.2 點 | 使用 120 分鐘 = 24 點 |
| 游泳池（SWIM） | 0.3 點 | 使用 60 分鐘 = 18 點 |

**計算公式：**
```
獲得點數 = 使用分鐘數 × 每分鐘點數
```

### 錯誤回應

#### 400 - QR Code 無效或過期
```json
{
  "code": 400,
  "message": "QR Code 無效或已過期",
  "data": null
}
```

#### 400 - 尚未進場
```json
{
  "code": 400,
  "message": "查無進場記錄，請先進場",
  "data": null
}
```

#### 400 - 已完成離場
```json
{
  "code": 400,
  "message": "已完成離場程序",
  "data": null
}
```

---

## 📊 進出場流程圖

```
使用者端                                    掃描器端
    │                                           │
    │ 1. 產生 QR Code                            │
    │    POST /qr/generate                      │
    │    { facility: "GYM" }                    │
    │                                           │
    │ 2. 顯示 QR Code（15秒有效）               │
    │                                           │
    │────────── 出示 QR Code ─────────────────>│
    │                                           │
    │                                     3. 掃描 QR Code
    │                                        POST /scanner/scan-entry
    │                                        { scannerId: "gym_entry_001",
    │                                          qrToken: "xxx" }
    │                                           │
    │<─────── 4. 進場成功 ─────────────────────│
    │         顯示：張三 進場成功                 │
    │                                           │
    │                                           │
    │         ... 使用場館 120 分鐘 ...         │
    │                                           │
    │                                           │
    │ 5. 產生 QR Code                            │
    │    POST /qr/generate                      │
    │    { facility: "GYM" }                    │
    │                                           │
    │────────── 出示 QR Code ─────────────────>│
    │                                           │
    │                                     6. 掃描 QR Code
    │                                        POST /scanner/scan-exit
    │                                        { scannerId: "gym_exit_001",
    │                                          qrToken: "yyy" }
    │                                           │
    │<─────── 7. 離場成功 ─────────────────────│
    │         顯示：使用 120 分鐘，獲得 24 點    │
    │                                           │
```

---

## 🔐 安全機制

### 1. QR Code 有效期限制

- ✅ **15 秒有效期**
- ✅ 過期後無法使用
- ✅ 防止 QR Code 被截圖後重複使用

### 2. 一次性使用

- ✅ QR Code 掃描後立即標記為已使用
- ✅ 無法重複掃描
- ✅ 每次進出場都需產生新的 QR Code

### 3. 票券狀態檢查

進場時檢查：
- ✅ 票券必須是 ACTIVE 狀態
- ✅ 票券未過期
- ✅ 場域匹配

### 4. 防止重複進場

- ✅ 必須完成「進場 → 離場」流程
- ✅ 無法同時進入兩個場域
- ✅ 資料庫層級檢查

---

## ⏰ 時間相關說明

### QR Code 過期時間

```
產生時間：2025-12-01 10:00:00
過期時間：2025-12-01 10:00:15
有效期限：15 秒
```

### 進出場時間記錄

```
進場時間：2025-12-01 10:00:30
離場時間：2025-12-01 12:00:30
使用時長：120 分鐘（2 小時）
```

### 點數發放時機

- ✅ 離場時立即計算並發放
- ✅ 自動建立點數異動記錄
- ✅ 可在點數帳戶查詢

---

## 🎯 使用場景

### 場景 1：正常進出場

1. 使用者到達健身房門口
2. 打開 APP，點擊「進場」
3. 選擇場域「健身房」
4. 產生 QR Code（15 秒有效）
5. 立即出示給門口掃描器
6. 掃描成功，閘門開啟
7. 使用場館 2 小時
8. 離開時，再次產生 QR Code
9. 出示給出口掃描器
10. 掃描成功，獲得 24 點回饋

### 場景 2：QR Code 過期

1. 使用者產生 QR Code
2. 等待超過 15 秒
3. 掃描時顯示「QR Code 已過期」
4. 使用者重新產生 QR Code
5. 立即掃描成功

### 場景 3：忘記離場

1. 使用者進場後忘記離場
2. 隔天想再次進場
3. 產生 QR Code 時顯示「請先完成離場程序」
4. 聯繫管理員手動處理
5. 或使用補登離場功能（如有實作）

### 場景 4：無可用票券

1. 使用者票券已過期
2. 嘗試產生 QR Code
3. 顯示「無可用的健身房票券」
4. 導向購票頁面

---

## 📱 前端 UI 建議

### QR Code 顯示頁面

```
┌─────────────────────────────────┐
│          健身房進場              │
├─────────────────────────────────┤
│                                 │
│     ┌───────────────────┐      │
│     │                   │      │
│     │   QR CODE HERE    │      │
│     │                   │      │
│     └───────────────────┘      │
│                                 │
│      有效時間：12 秒             │
│      ███████████░░░              │
│                                 │
│  請立即出示給掃描器              │
│  QR Code 15 秒後過期             │
│                                 │
│     [重新產生 QR Code]           │
└─────────────────────────────────┘
```

### 倒數計時動畫

```javascript
// 建議實作
const QR_CODE_LIFETIME = 15; // 15 秒

// 顯示倒數
setInterval(() => {
  remainingSeconds--;
  updateProgressBar();
  
  if (remainingSeconds <= 0) {
    showExpiredMessage();
    clearQRCode();
  }
}, 1000);
```

### 掃描成功提示（掃描器端）

```
┌─────────────────────────────────┐
│           ✓ 進場成功            │
├─────────────────────────────────┤
│                                 │
│         張三                    │
│         健身房月票              │
│         剩餘 25 天               │
│                                 │
│    進場時間：10:00              │
│                                 │
│         歡迎光臨！              │
└─────────────────────────────────┘
```

```
┌─────────────────────────────────┐
│           ✓ 離場成功            │
├─────────────────────────────────┤
│                                 │
│         張三                    │
│                                 │
│    使用時長：2 小時 0 分鐘       │
│    獲得點數：+ 24 點            │
│                                 │
│    離場時間：12:00              │
│                                 │
│      謝謝光臨，下次再見！        │
└─────────────────────────────────┘
```

---

## ⚠️ 重要注意事項

### 1. QR Code 使用時機

✅ **進場時：** 在門口時才產生，立即掃描  
✅ **離場時：** 在出口時才產生，立即掃描  
❌ **不要提前產生：** 會導致過期

### 2. 網路延遲處理

```javascript
// 建議加上 loading 狀態
const [loading, setLoading] = useState(false);

const generateQR = async () => {
  setLoading(true);
  try {
    const response = await api.post('/qr/generate', { facility: 'GYM' });
    // 顯示 QR Code
  } finally {
    setLoading(false);
  }
};
```

### 3. 錯誤處理

```javascript
// 根據錯誤訊息顯示不同提示
if (error.message.includes('無可用')) {
  // 導向購票頁面
  navigate('/buy-ticket');
} else if (error.message.includes('已過期')) {
  // 導向票券管理頁面
  navigate('/my-tickets');
} else if (error.message.includes('已暫停')) {
  // 提示恢復票券
  showResumeTicketDialog();
}
```

### 4. 場域匹配

```javascript
// 根據使用者位置自動選擇場域
const getCurrentFacility = () => {
  // 可以使用 GPS 或讓使用者手動選擇
  const location = getUserLocation();
  
  if (isNearGym(location)) {
    return 'GYM';
  } else if (isNearPool(location)) {
    return 'SWIM';
  } else {
    return null; // 讓使用者選擇
  }
};
```

### 5. 離線處理

- ❌ QR Code 必須線上產生
- ❌ 不支援離線模式
- ✅ 建議檢查網路狀態後再產生

---

## 🔄 與其他 API 的關聯

### 完整流程整合

```
1. 購買票券
   POST /ticket-orders
   ↓
2. 查詢我的票券
   GET /purchased-tickets/my-tickets/GYM?status=ACTIVE
   ↓
3. 產生 QR Code
   POST /qr/generate { facility: "GYM" }
   ↓
4. 掃描進場
   POST /scanner/scan-entry { scannerId: "...", qrToken: "..." }
   ↓
5. 使用場館
   ↓
6. 產生 QR Code
   POST /qr/generate { facility: "GYM" }
   ↓
7. 掃描離場
   POST /scanner/scan-exit { scannerId: "...", qrToken: "..." }
   ↓
8. 查詢點數（自動獲得回饋點數）
   GET /point-accounts/my-account
   ↓
9. 查詢進場記錄
   GET /entry-logs/my-logs
```

---

## 📝 前端實作 Checklist

- [ ] 實作 QR Code 產生頁面
- [ ] 顯示 QR Code（使用 qrcode.react）
- [ ] 實作 15 秒倒數計時
- [ ] 倒數進度條動畫
- [ ] QR Code 過期提示
- [ ] 重新產生按鈕
- [ ] 場域選擇（健身房/游泳池）
- [ ] 無可用票券提示
- [ ] 錯誤處理（網路、權限等）
- [ ] Loading 狀態
- [ ] 成功/失敗音效（可選）
- [ ] 震動回饋（可選）
- [ ] 深色模式支援
- [ ] 橫向模式支援（QR Code 更大）

---

**文檔版本：** v1.0  
**最後更新：** 2025-12-01

