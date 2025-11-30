# 點數系統 API

## 📋 API 清單

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| GET | `/point-accounts/my-account` | 查詢我的點數帳戶 | 需登入 |
| GET | `/point-logs/my-logs` | 點數異動記錄（分頁） | 需登入 |

---

## 1️⃣ 查詢我的點數帳戶

### 請求

```http
GET /api/v1/point-accounts/my-account
Authorization: Bearer {accessToken}
```

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": 1,
    "balance": 1250,
    "lastUpdated": "2025-12-01T12:00:30",
    "createdTime": "2025-11-01T10:00:00"
  }
}
```

### 回應欄位說明

| 欄位 | 類型 | 說明 |
|------|------|------|
| id | number | 點數帳戶 ID |
| balance | number | 點數餘額 |
| lastUpdated | string | 最後更新時間 |
| createdTime | string | 帳戶建立時間 |

---

## 2️⃣ 查詢點數異動記錄（分頁）

### 請求

```http
GET /api/v1/point-logs/my-logs?page=0&size=20
Authorization: Bearer {accessToken}
```

### 查詢參數

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| page | number | ❌ | 頁碼（從 0 開始，預設 0） |
| size | number | ❌ | 每頁筆數（預設 20） |

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "content": [
      {
        "id": 1,
        "type": "REWARD_ENTRY",
        "amount": 24,
        "balanceBefore": 1226,
        "balanceAfter": 1250,
        "description": "健身房進場回饋：使用 120 分鐘",
        "idempotencyKey": "uuid-xxx-yyy-zzz",
        "createdTime": "2025-12-01T12:00:30"
      },
      {
        "id": 2,
        "type": "REDEEM",
        "amount": -50,
        "balanceBefore": 1276,
        "balanceAfter": 1226,
        "description": "訂單折抵：ORD20251201001",
        "idempotencyKey": "uuid-aaa-bbb-ccc",
        "createdTime": "2025-12-01T10:00:00"
      },
      {
        "id": 3,
        "type": "REWARD_TICKET",
        "amount": 100,
        "balanceBefore": 1176,
        "balanceAfter": 1276,
        "description": "購買票券回饋",
        "idempotencyKey": "uuid-ddd-eee-fff",
        "createdTime": "2025-12-01T09:00:00"
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 20
    },
    "totalPages": 1,
    "totalElements": 3,
    "number": 0,
    "size": 20,
    "first": true,
    "last": true,
    "empty": false
  }
}
```

### 回應欄位說明

| 欄位 | 類型 | 說明 |
|------|------|------|
| id | number | 異動記錄 ID |
| type | string | 異動類型（見下方說明） |
| amount | number | 異動金額（正數為增加，負數為減少） |
| balanceBefore | number | 異動前餘額 |
| balanceAfter | number | 異動後餘額 |
| description | string | 異動說明 |
| idempotencyKey | string | 冪等鍵（UUID，防止重複扣款） |
| createdTime | string | 異動時間 |

---

## 💰 點數異動類型說明

### 異動類型列表

| 類型 | 說明 | 金額 | 觸發時機 |
|------|------|------|---------|
| REWARD_ENTRY | 進場回饋 | + | 掃描離場時自動發放 |
| REWARD_TICKET | 購票回饋 | + | 購買票券完成時發放 |
| REDEEM | 訂單折抵 | - | 建立訂單使用點數時 |
| REFUND | 訂單取消退還 | + | 取消訂單時退還 |
| SYSTEM_ADJUSTMENT | 系統調整 | +/- | 管理者手動調整 |

### 詳細說明

#### 1. REWARD_ENTRY（進場回饋）

**觸發時機：** 掃描離場時  
**計算方式：**
- 健身房：使用分鐘數 × 0.2 點
- 游泳池：使用分鐘數 × 0.3 點

**範例：**
```
使用健身房 120 分鐘
獲得點數 = 120 × 0.2 = 24 點
```

**Description 格式：**
```
健身房進場回饋：使用 120 分鐘
游泳池進場回饋：使用 60 分鐘
```

#### 2. REWARD_TICKET（購票回饋）

**觸發時機：** 訂單付款完成時  
**計算方式：** 依票券方案設定的回饋比率

**範例：**
```
購買 1000 元票券
回饋比率 10%
獲得點數 = 1000 × 0.1 = 100 點
```

**Description 格式：**
```
購買票券回饋
```

#### 3. REDEEM（訂單折抵）

**觸發時機：** 建立訂單使用點數時  
**計算方式：** 使用者指定的點數金額（1 點 = 1 元）

**範例：**
```
訂單金額 1000 元
使用 50 點折抵
實付金額 = 1000 - 50 = 950 元
```

**Description 格式：**
```
訂單折抵：ORD20251201001
```

#### 4. REFUND（訂單取消退還）

**觸發時機：** 取消訂單時  
**計算方式：** 退還訂單折抵的點數

**範例：**
```
取消訂單 ORD20251201001
該訂單使用了 50 點
退還 50 點
```

**Description 格式：**
```
訂單取消退還：ORD20251201001
```

#### 5. SYSTEM_ADJUSTMENT（系統調整）

**觸發時機：** 管理者手動調整  
**計算方式：** 管理者指定

**範例：**
```
補償會員
增加 100 點
```

**Description 格式：**
```
系統調整：{原因說明}
```

---

## 📊 點數流動示意圖

```
               點數來源
                  │
        ┌─────────┴─────────┐
        ↓                   ↓
   進場回饋            購票回饋
  (離場時發放)        (付款完成)
        │                   │
        └─────────┬─────────┘
                  ↓
              點數帳戶
              (balance)
                  │
        ┌─────────┴─────────┐
        ↓                   ↓
    訂單折抵            訂單取消退還
   (建立訂單)           (取消訂單)
```

---

## 💡 點數使用規則

### 1. 點數比例

| 項目 | 比例 | 說明 |
|------|------|------|
| 訂單折抵 | 1 點 = 1 元 | 可直接折抵訂單金額 |
| 進場回饋 | 每分鐘 0.2-0.3 點 | 依場域不同 |
| 購票回饋 | 依方案設定 | 通常為 5-10% |

### 2. 使用限制

✅ **可折抵訂單：** 點數可用於購買票券時折抵金額  
✅ **無使用期限：** 點數永久有效  
✅ **無最低使用限制：** 1 點起即可使用  
❌ **不可提現：** 點數無法兌換現金  
❌ **不可轉讓：** 點數無法轉移給其他會員  

### 3. 折抵規則

- ✅ 折抵點數不可超過訂單金額
- ✅ 點數餘額即時檢查
- ✅ 取消訂單後點數自動退還
- ✅ 點數與折扣碼可同時使用（如有實作）

---

## 🎯 使用場景

### 場景 1：查看點數餘額

**用途：** 首頁、個人中心顯示點數  
**API：** `GET /point-accounts/my-account`  
**顯示：** 點數餘額、最後更新時間

### 場景 2：建立訂單前查詢可用點數

**用途：** 確認可折抵金額  
**API：** `GET /point-accounts/my-account`  
**邏輯：**
```javascript
const availablePoints = pointAccount.balance;
const maxRedeemable = Math.min(availablePoints, orderAmount);
```

### 場景 3：查看點數異動明細

**用途：** 點數明細頁面  
**API：** `GET /point-logs/my-logs?page=0&size=20`  
**顯示：** 異動類型、金額、時間、餘額變化

### 場景 4：進場後查看獲得點數

**用途：** 離場後提示獲得點數  
**流程：**
1. 掃描離場
2. 系統自動計算並發放點數
3. 查詢最新點數記錄
4. 顯示「恭喜獲得 24 點」

---

## 📱 UI 顯示建議

### 點數帳戶卡片

```
┌─────────────────────────────────┐
│         我的點數                 │
├─────────────────────────────────┤
│                                 │
│          1,250 點               │
│                                 │
│    最後更新：2025-12-01 12:00    │
│                                 │
│    [查看明細] [如何獲得點數]     │
└─────────────────────────────────┘
```

### 點數異動記錄

```
┌─────────────────────────────────┐
│       點數異動記錄               │
├─────────────────────────────────┤
│ 2025-12-01 12:00                │
│ 進場回饋                    +24 │
│ 健身房進場回饋：使用 120 分鐘   │
│ 餘額：1,250 點                  │
├─────────────────────────────────┤
│ 2025-12-01 10:00                │
│ 訂單折抵                    -50 │
│ 訂單折抵：ORD20251201001        │
│ 餘額：1,226 點                  │
├─────────────────────────────────┤
│ 2025-12-01 09:00                │
│ 購票回饋                   +100 │
│ 購買票券回饋                    │
│ 餘額：1,276 點                  │
└─────────────────────────────────┘
```

### 點數折抵輸入

```
┌─────────────────────────────────┐
│         確認訂單                 │
├─────────────────────────────────┤
│ 健身房月票                      │
│ 原價：NT$ 1,000                 │
│                                 │
│ 使用點數折抵：                  │
│ ┌─────────────────┐             │
│ │ 50              │ 點          │
│ └─────────────────┘             │
│ 可用點數：1,250 點              │
│                                 │
│ 折抵金額：-NT$ 50               │
│ ──────────────────────────────  │
│ 實付金額：NT$ 950               │
│                                 │
│     [確認購買]                  │
└─────────────────────────────────┘
```

---

## 🎨 UI 互動建議

### 點數變化動畫

```javascript
// 點數增加動畫
const animatePointsIncrease = (from, to) => {
  const duration = 1000; // 1 秒
  const steps = 60;
  const increment = (to - from) / steps;
  
  let current = from;
  const timer = setInterval(() => {
    current += increment;
    updateDisplay(Math.round(current));
    
    if (current >= to) {
      clearInterval(timer);
      updateDisplay(to);
      showConfetti(); // 慶祝動畫
    }
  }, duration / steps);
};

// 使用範例
// 從 1226 點增加到 1250 點
animatePointsIncrease(1226, 1250);
```

### 點數類型圖示

```javascript
const getTypeIcon = (type) => {
  const icons = {
    'REWARD_ENTRY': '🎁',    // 進場回饋
    'REWARD_TICKET': '🎉',   // 購票回饋
    'REDEEM': '💳',          // 訂單折抵
    'REFUND': '↩️',           // 退還
    'SYSTEM_ADJUSTMENT': '⚙️' // 系統調整
  };
  return icons[type] || '📝';
};
```

### 點數類型顏色

```css
.point-log-item {
  border-left: 3px solid;
}

.type-reward-entry { border-color: #28a745; } /* 綠色 */
.type-reward-ticket { border-color: #17a2b8; } /* 藍色 */
.type-redeem { border-color: #dc3545; } /* 紅色 */
.type-refund { border-color: #ffc107; } /* 黃色 */
.type-system-adjustment { border-color: #6c757d; } /* 灰色 */
```

---

## ⚠️ 重要注意事項

### 1. 點數餘額顯示

✅ **即時更新：** 每次操作後重新查詢  
✅ **格式化顯示：** 使用千分位符號（1,250）  
✅ **動畫效果：** 增加時有動畫提示  

### 2. 點數異動記錄

✅ **分頁載入：** 避免一次載入過多資料  
✅ **下拉刷新：** 支援手動刷新  
✅ **無限滾動：** 滾動到底部自動載入下一頁  

### 3. 點數折抵驗證

```javascript
// 前端驗證
const validatePointRedeemed = (points, balance, orderAmount) => {
  if (points < 0) {
    return '點數不可為負數';
  }
  if (points > balance) {
    return '點數餘額不足';
  }
  if (points > orderAmount) {
    return '折抵點數不可超過訂單金額';
  }
  return null; // 驗證通過
};
```

### 4. 錯誤處理

```javascript
// 查詢點數失敗
if (error.response?.status === 404) {
  // 點數帳戶不存在（理論上不會發生）
  console.error('點數帳戶不存在');
} else {
  // 其他錯誤
  showError('載入點數失敗，請稍後再試');
}
```

### 5. 快取策略

```javascript
// 點數餘額可以快取 5 分鐘
const CACHE_DURATION = 5 * 60 * 1000; // 5 分鐘

const getCachedBalance = () => {
  const cached = localStorage.getItem('pointBalance');
  if (cached) {
    const { balance, timestamp } = JSON.parse(cached);
    if (Date.now() - timestamp < CACHE_DURATION) {
      return balance;
    }
  }
  return null;
};

const setCachedBalance = (balance) => {
  localStorage.setItem('pointBalance', JSON.stringify({
    balance,
    timestamp: Date.now()
  }));
};
```

---

## 🔄 與其他 API 的關聯

### 完整點數流程

```
1. 註冊會員
   POST /auth/register
   → 自動建立點數帳戶（餘額 0）
   
2. 購買票券
   POST /ticket-orders
   → 付款完成後自動發放購票回饋點數
   
3. 進場離場
   POST /scanner/scan-entry
   POST /scanner/scan-exit
   → 離場時自動計算並發放進場回饋點數
   
4. 使用點數折抵
   POST /ticket-orders { pointRedeemed: 50 }
   → 建立訂單時扣除點數
   
5. 取消訂單
   POST /ticket-orders/{orderId}/cancel
   → 自動退還折抵的點數
   
6. 查詢點數
   GET /point-accounts/my-account
   GET /point-logs/my-logs
   → 隨時查看餘額和異動記錄
```

---

## 📊 統計資訊建議

### 點數統計頁面

可以顯示：
- ✅ 本月獲得點數
- ✅ 本月使用點數
- ✅ 累計獲得點數
- ✅ 累計使用點數
- ✅ 點數來源分析（圖表）

**API 實作建議：** 前端根據 `/point-logs/my-logs` 的資料自行統計

---

## 📝 前端實作 Checklist

- [ ] 實作點數帳戶顯示（首頁/個人中心）
- [ ] 實作點數異動記錄頁面（分頁）
- [ ] 實作點數增加動畫
- [ ] 實作異動類型圖示和顏色
- [ ] 實作點數折抵輸入驗證
- [ ] 實作即時餘額檢查
- [ ] 實作點數不足提示
- [ ] 實作下拉刷新
- [ ] 實作無限滾動載入
- [ ] 實作 Loading 狀態
- [ ] 實作空狀態（無記錄）
- [ ] 實作錯誤處理
- [ ] 實作千分位格式化
- [ ] 實作日期格式化
- [ ] 實作點數規則說明頁面

---

**文檔版本：** v1.0  
**最後更新：** 2025-12-01

