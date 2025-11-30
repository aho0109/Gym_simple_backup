# 進場記錄 API

## 📋 API 清單

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| GET | `/entry-logs/my-logs` | 我的進場記錄（分頁） | 需登入 |
| GET | `/entry-logs/my-logs/{facility}` | 特定場域進場記錄 | 需登入 |

---

## 1️⃣ 查詢我的進場記錄（分頁）

### 請求

```http
GET /api/v1/entry-logs/my-logs?page=0&size=20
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
        "facility": "GYM",
        "facilityName": "健身房",
        "entryTime": "2025-12-01T10:00:30",
        "exitTime": "2025-12-01T12:00:30",
        "durationMinutes": 120,
        "pointsEarned": 24,
        "ticketTitle": "健身房月票",
        "status": "COMPLETED"
      },
      {
        "id": 2,
        "facility": "SWIM",
        "facilityName": "游泳池",
        "entryTime": "2025-11-30T14:00:00",
        "exitTime": "2025-11-30T15:30:00",
        "durationMinutes": 90,
        "pointsEarned": 27,
        "ticketTitle": "游泳池月票",
        "status": "COMPLETED"
      },
      {
        "id": 3,
        "facility": "GYM",
        "facilityName": "健身房",
        "entryTime": "2025-11-29T18:00:00",
        "exitTime": null,
        "durationMinutes": null,
        "pointsEarned": null,
        "ticketTitle": "健身房月票",
        "status": "IN_PROGRESS"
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
| id | number | 進場記錄 ID |
| facility | string | 場域類型代碼（GYM/SWIM） |
| facilityName | string | 場域名稱 |
| entryTime | string | 進場時間 |
| exitTime | string \| null | 離場時間（進行中為 null） |
| durationMinutes | number \| null | 使用時長（分鐘，進行中為 null） |
| pointsEarned | number \| null | 獲得點數（進行中為 null） |
| ticketTitle | string | 使用的票券名稱 |
| status | string | 狀態（COMPLETED/IN_PROGRESS） |

### 狀態說明

| 狀態 | 說明 | exitTime | durationMinutes | pointsEarned |
|------|------|----------|-----------------|--------------|
| COMPLETED | 已完成（已離場） | 有值 | 有值 | 有值 |
| IN_PROGRESS | 進行中（尚未離場） | null | null | null |

---

## 2️⃣ 查詢特定場域進場記錄

### 請求

```http
GET /api/v1/entry-logs/my-logs/{facility}?page=0&size=20
Authorization: Bearer {accessToken}
```

### 路徑參數

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| facility | string | ✅ | 場域類型（GYM 或 SWIM） |

### 查詢參數

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| page | number | ❌ | 頁碼（從 0 開始，預設 0） |
| size | number | ❌ | 每頁筆數（預設 20） |

### 範例

**查詢健身房進場記錄：**
```http
GET /api/v1/entry-logs/my-logs/GYM?page=0&size=20
```

**查詢游泳池進場記錄：**
```http
GET /api/v1/entry-logs/my-logs/SWIM?page=0&size=20
```

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "content": [
      {
        "id": 1,
        "facility": "GYM",
        "facilityName": "健身房",
        "entryTime": "2025-12-01T10:00:30",
        "exitTime": "2025-12-01T12:00:30",
        "durationMinutes": 120,
        "pointsEarned": 24,
        "ticketTitle": "健身房月票",
        "status": "COMPLETED"
      },
      {
        "id": 3,
        "facility": "GYM",
        "facilityName": "健身房",
        "entryTime": "2025-11-29T18:00:00",
        "exitTime": null,
        "durationMinutes": null,
        "pointsEarned": null,
        "ticketTitle": "健身房月票",
        "status": "IN_PROGRESS"
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 20
    },
    "totalPages": 1,
    "totalElements": 2,
    "number": 0,
    "size": 20,
    "first": true,
    "last": true,
    "empty": false
  }
}
```

### 錯誤回應

#### 400 - 無效的場域類型
```json
{
  "code": 400,
  "message": "無效的場域類型，只能是 GYM 或 SWIM",
  "data": null
}
```

---

## 📊 進場記錄狀態說明

### 完整流程

```
1. 產生 QR Code
   ↓
2. 掃描進場
   → 建立進場記錄（status = IN_PROGRESS）
   → entryTime = 當前時間
   → exitTime = null
   ↓
3. 使用場館
   ↓
4. 產生 QR Code
   ↓
5. 掃描離場
   → 更新進場記錄（status = COMPLETED）
   → exitTime = 當前時間
   → 計算 durationMinutes
   → 計算並發放 pointsEarned
```

### 狀態轉換

```
進場 → IN_PROGRESS (進行中)
         ↓
      掃描離場
         ↓
     COMPLETED (已完成)
```

---

## 🎯 使用場景

### 場景 1：查看所有進場記錄

**用途：** 進場記錄頁面  
**API：** `GET /entry-logs/my-logs?page=0&size=20`  
**顯示：** 所有場域的進場記錄，按時間倒序

### 場景 2：查看特定場域記錄

**用途：** 篩選健身房或游泳池記錄  
**API：** `GET /entry-logs/my-logs/GYM?page=0&size=20`  
**顯示：** 只顯示該場域的記錄

### 場景 3：統計使用次數

**用途：** 個人中心顯示統計  
**資料來源：** 從進場記錄中統計  
**計算：**
```javascript
const totalVisits = entryLogs.filter(log => log.status === 'COMPLETED').length;
const gymVisits = entryLogs.filter(log => log.facility === 'GYM' && log.status === 'COMPLETED').length;
const swimVisits = entryLogs.filter(log => log.facility === 'SWIM' && log.status === 'COMPLETED').length;
```

### 場景 4：計算總使用時長

**用途：** 統計本月使用時長  
**資料來源：** 從進場記錄中統計  
**計算：**
```javascript
const totalMinutes = entryLogs
  .filter(log => log.status === 'COMPLETED')
  .reduce((sum, log) => sum + log.durationMinutes, 0);

const totalHours = Math.floor(totalMinutes / 60);
```

### 場景 5：計算總獲得點數

**用途：** 統計本月獲得點數  
**資料來源：** 從進場記錄中統計  
**計算：**
```javascript
const totalPoints = entryLogs
  .filter(log => log.status === 'COMPLETED')
  .reduce((sum, log) => sum + log.pointsEarned, 0);
```

---

## 📱 UI 顯示建議

### 進場記錄列表

```
┌─────────────────────────────────┐
│       進場記錄                   │
├─────────────────────────────────┤
│ [全部] [健身房] [游泳池]         │
├─────────────────────────────────┤
│ ┌─────────────────────────────┐ │
│ │ 🏋️ 健身房 - 健身房月票       │ │
│ │ 2025-12-01 10:00 - 12:00    │ │
│ │ 使用時長：2 小時 0 分鐘      │ │
│ │ 獲得點數：+24 點             │ │
│ │ [已完成]                    │ │
│ └─────────────────────────────┘ │
│                                 │
│ ┌─────────────────────────────┐ │
│ │ 🏊 游泳池 - 游泳池月票       │ │
│ │ 2025-11-30 14:00 - 15:30    │ │
│ │ 使用時長：1 小時 30 分鐘     │ │
│ │ 獲得點數：+27 點             │ │
│ │ [已完成]                    │ │
│ └─────────────────────────────┘ │
│                                 │
│ ┌─────────────────────────────┐ │
│ │ 🏋️ 健身房 - 健身房月票       │ │
│ │ 2025-11-29 18:00            │ │
│ │ 使用中...                   │ │
│ │ [進行中]                    │ │
│ └─────────────────────────────┘ │
└─────────────────────────────────┘
```

### 統計卡片

```
┌─────────────────────────────────┐
│         本月統計                 │
├─────────────────────────────────┤
│ ┌──────────┐ ┌──────────┐      │
│ │ 使用次數  │ │ 使用時長  │      │
│ │   15 次  │ │  30 小時 │      │
│ └──────────┘ └──────────┘      │
│                                 │
│ ┌──────────┐ ┌──────────┐      │
│ │ 健身房   │ │ 游泳池   │      │
│ │  10 次   │ │  5 次    │      │
│ └──────────┘ └──────────┘      │
│                                 │
│ 獲得點數：+360 點               │
└─────────────────────────────────┘
```

---

## 🎨 UI 互動建議

### 時間顯示格式化

```javascript
// 格式化進場時間
const formatEntryTime = (entryTime, exitTime) => {
  const entry = new Date(entryTime);
  
  if (!exitTime) {
    // 進行中
    return `${formatDate(entry)} ${formatTime(entry)} - 使用中`;
  }
  
  const exit = new Date(exitTime);
  
  if (isSameDay(entry, exit)) {
    // 同一天
    return `${formatDate(entry)} ${formatTime(entry)} - ${formatTime(exit)}`;
  } else {
    // 跨天
    return `${formatDateTime(entry)} - ${formatDateTime(exit)}`;
  }
};

// 範例輸出：
// "2025-12-01 10:00 - 12:00"
// "2025-12-01 23:00 - 2025-12-02 01:00"
// "2025-12-01 10:00 - 使用中"
```

### 使用時長格式化

```javascript
const formatDuration = (minutes) => {
  if (!minutes) return '使用中...';
  
  const hours = Math.floor(minutes / 60);
  const mins = minutes % 60;
  
  if (hours > 0) {
    return `${hours} 小時 ${mins} 分鐘`;
  } else {
    return `${mins} 分鐘`;
  }
};

// 範例輸出：
// "2 小時 0 分鐘"
// "1 小時 30 分鐘"
// "45 分鐘"
```

### 狀態徽章顏色

```css
.status-badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.status-completed {
  background: #d4edda;
  color: #155724;
}

.status-in-progress {
  background: #fff3cd;
  color: #856404;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}
```

### 場域圖示

```javascript
const getFacilityIcon = (facility) => {
  const icons = {
    'GYM': '🏋️',   // 健身房
    'SWIM': '🏊'   // 游泳池
  };
  return icons[facility] || '📍';
};
```

---

## 📊 統計功能建議

### 本月統計

**資料來源：** 篩選當月的進場記錄

```javascript
const getCurrentMonthLogs = (logs) => {
  const now = new Date();
  const currentMonth = now.getMonth();
  const currentYear = now.getFullYear();
  
  return logs.filter(log => {
    const logDate = new Date(log.entryTime);
    return logDate.getMonth() === currentMonth && 
           logDate.getFullYear() === currentYear &&
           log.status === 'COMPLETED';
  });
};

// 統計
const monthLogs = getCurrentMonthLogs(allLogs);
const stats = {
  totalVisits: monthLogs.length,
  totalMinutes: monthLogs.reduce((sum, log) => sum + log.durationMinutes, 0),
  totalPoints: monthLogs.reduce((sum, log) => sum + log.pointsEarned, 0),
  gymVisits: monthLogs.filter(log => log.facility === 'GYM').length,
  swimVisits: monthLogs.filter(log => log.facility === 'SWIM').length
};
```

### 圖表顯示

**使用次數趨勢圖（折線圖）：**
- X 軸：日期（本月 1-31 日）
- Y 軸：使用次數
- 可區分健身房和游泳池

**使用時長分布圖（圓餅圖）：**
- 健身房使用時長 vs 游泳池使用時長

**獲得點數趨勢圖（柱狀圖）：**
- X 軸：日期
- Y 軸：獲得點數

---

## ⚠️ 重要注意事項

### 1. 進行中的記錄

✅ **顯示提示：** 清楚標示「使用中」  
✅ **無法離場：** 提示使用者到出口掃描離場  
✅ **時間顯示：** 只顯示進場時間  

### 2. 分頁載入

✅ **預設排序：** 按進場時間倒序（最新的在前面）  
✅ **分頁大小：** 建議 20 筆  
✅ **無限滾動：** 滾動到底部自動載入下一頁  

### 3. 篩選功能

✅ **場域篩選：** 健身房、游泳池、全部  
✅ **狀態篩選：** 已完成、進行中（可選）  
✅ **日期篩選：** 本月、上月、自訂範圍（可選）  

### 4. 空狀態處理

```javascript
if (entryLogs.length === 0) {
  return (
    <div className="empty-state">
      <p>尚無進場記錄</p>
      <p>快去運動吧！</p>
      <button onClick={() => navigate('/buy-ticket')}>
        購買票券
      </button>
    </div>
  );
}
```

### 5. 錯誤處理

```javascript
// 載入失敗
if (error) {
  return (
    <div className="error-state">
      <p>載入失敗，請稍後再試</p>
      <button onClick={retry}>重試</button>
    </div>
  );
}
```

---

## 🔄 與其他 API 的關聯

### 完整流程

```
1. 購買票券
   POST /ticket-orders
   ↓
2. 產生 QR Code
   POST /qr/generate { facility: "GYM" }
   ↓
3. 掃描進場
   POST /scanner/scan-entry
   → 建立進場記錄（IN_PROGRESS）
   ↓
4. 使用場館
   ↓
5. 產生 QR Code
   POST /qr/generate { facility: "GYM" }
   ↓
6. 掃描離場
   POST /scanner/scan-exit
   → 更新進場記錄（COMPLETED）
   → 計算並發放點數
   ↓
7. 查詢進場記錄
   GET /entry-logs/my-logs
   → 查看使用歷史
   ↓
8. 查詢點數
   GET /point-accounts/my-account
   → 查看獲得的點數
```

---

## 🔍 進階功能建議

### 1. 匯出記錄

**功能：** 匯出 CSV 或 PDF  
**實作：** 前端根據 API 資料產生檔案

```javascript
const exportToCsv = (logs) => {
  const header = '日期,場域,進場時間,離場時間,使用時長,獲得點數\n';
  const rows = logs.map(log => 
    `${formatDate(log.entryTime)},${log.facilityName},${formatTime(log.entryTime)},${formatTime(log.exitTime)},${log.durationMinutes},${log.pointsEarned}`
  ).join('\n');
  
  const csv = header + rows;
  downloadFile(csv, 'entry-logs.csv');
};
```

### 2. 搜尋功能

**功能：** 依日期範圍搜尋  
**實作：** 前端篩選或後端新增 API

```javascript
const filterByDateRange = (logs, startDate, endDate) => {
  return logs.filter(log => {
    const entryDate = new Date(log.entryTime);
    return entryDate >= startDate && entryDate <= endDate;
  });
};
```

### 3. 最愛場域統計

**功能：** 顯示最常去的場域  
**實作：** 統計進場次數

```javascript
const getFavorite Facility = (logs) => {
  const gymCount = logs.filter(log => log.facility === 'GYM').length;
  const swimCount = logs.filter(log => log.facility === 'SWIM').length;
  
  return gymCount > swimCount ? 'GYM' : 'SWIM';
};
```

---

## 📝 前端實作 Checklist

- [ ] 實作進場記錄列表頁面（分頁）
- [ ] 實作場域篩選（全部/健身房/游泳池）
- [ ] 實作狀態顯示（已完成/進行中）
- [ ] 實作時間格式化顯示
- [ ] 實作使用時長格式化
- [ ] 實作場域圖示
- [ ] 實作下拉刷新
- [ ] 實作無限滾動載入
- [ ] 實作 Loading 狀態
- [ ] 實作空狀態（無記錄）
- [ ] 實作錯誤處理
- [ ] 實作本月統計卡片
- [ ] 實作使用次數統計
- [ ] 實作使用時長統計
- [ ] 實作獲得點數統計
- [ ] 實作日期範圍篩選（可選）
- [ ] 實作匯出功能（可選）

---

**文檔版本：** v1.0  
**最後更新：** 2025-12-01

