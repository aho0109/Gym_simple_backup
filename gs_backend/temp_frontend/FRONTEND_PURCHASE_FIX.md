# 前端購買功能完整修復報告

## 🐛 發現的問題

### 1. 使用了不存在的 `facilityName` 欄位
**位置**:
- `PurchaseModal.vue` - 第 16 行
- `TicketPlans.vue` - 第 29 行

**問題**: 後端返回的是 `facility` (值為 "GYM" 或 "SWIM")，不是 `facilityName`

### 2. 使用假設的可用點數
**位置**: `PurchaseModal.vue`

**問題**:
```javascript
const availablePoints = computed(() => {
  // TODO: 從實際的點數帳戶獲取
  return 500 // 假設值，需要從後端獲取
})
```

### 3. 硬編碼的回饋比例
**問題**:
```javascript
const pointReward = computed(() => {
  // 假設回饋率為 20%（實際應從 plan.rewardRateValue 計算）
  return Math.floor(props.plan.price * 0.2)
})
```

---

## ✅ 修復內容

### 1. 修復 `facilityName` → `facility`

#### PurchaseModal.vue
```vue
<!-- 修復前 -->
<span>{{ plan.facilityName }}</span>

<!-- 修復後 -->
<span>{{ getFacilityName(plan.facility) }}</span>
```

#### TicketPlans.vue
```vue
<!-- 修復前 -->
<div class="facility-badge">{{ plan.facilityName }}</div>

<!-- 修復後 -->
<div class="facility-badge">{{ getFacilityName(plan.facility) }}</div>
```

#### 添加轉換方法
```javascript
const getFacilityName = (facility) => {
  const facilityMap = {
    'GYM': '🏋️ 健身房',
    'SWIM': '🏊 游泳池'
  }
  return facilityMap[facility] || facility
}
```

---

### 2. 使用真實的點數帳戶 API

#### 修復前
```javascript
const availablePoints = computed(() => {
  return 500 // 假設值
})
```

#### 修復後
```javascript
import { getMyPointAccount } from '@/api/point'

const pointBalance = ref(0)
const loadingPoints = ref(false)

// 真實的可用點數
const availablePoints = computed(() => {
  return Math.floor(pointBalance.value)
})

// 載入點數帳戶
const loadPointAccount = async () => {
  loadingPoints.value = true
  try {
    const response = await getMyPointAccount()
    if (response.data.code === 200) {
      pointBalance.value = response.data.apiData.balance || 0
      console.log('✅ 點數帳戶載入成功，餘額:', pointBalance.value)
    }
  } catch (error) {
    console.error('❌ 載入點數帳戶失敗:', error)
    pointBalance.value = 0
  } finally {
    loadingPoints.value = false
  }
}

// 每次打開對話框時重新載入點數
watch(() => props.show, (newVal) => {
  if (newVal) {
    // ...其他重置邏輯
    loadPointAccount()
  }
})
```

---

### 3. 使用實際的回饋比例

#### 修復前
```javascript
const pointReward = computed(() => {
  return Math.floor(props.plan.price * 0.2) // 硬編碼 20%
})
```

#### 修復後
```javascript
const pointReward = computed(() => {
  // 從 plan 中讀取實際回饋率，如果沒有則預設 0.2
  const rate = props.plan.rewardRateValue || 0.2
  return (props.plan.price * rate).toFixed(1)
})
```

---

## 🔄 完整的數據流

### 購買確認對話框開啟時
```
1. 用戶點擊「立即購買」
   ↓
2. 打開 PurchaseModal
   ↓
3. watch 偵測到 show = true
   ↓
4. 調用 loadPointAccount()
   ↓
5. GET /api/v1/point-accounts/my-account
   ↓
6. 獲取真實餘額: { balance: 123.5 }
   ↓
7. 更新 pointBalance.value = 123.5
   ↓
8. availablePoints = Math.floor(123.5) = 123
   ↓
9. 顯示「可用點數：123」
```

### 購買回饋計算
```
假設票券方案：
- price: 500
- rewardRateValue: 0.2

計算：
pointReward = 500 * 0.2 = 100.0
顯示：「購買回饋 +100.0 點」
```

---

## 📝 修改的檔案

### 1. PurchaseModal.vue
**修改**:
- ✅ 修復 `facilityName` → `facility`
- ✅ 添加 `getFacilityName()` 方法
- ✅ 導入 `getMyPointAccount` API
- ✅ 實現真實點數載入
- ✅ 使用實際回饋比例

**新增功能**:
- 每次打開對話框時自動載入最新點數
- Console 輸出點數載入狀態（便於除錯）
- 點數載入失敗時預設為 0（防錯）

### 2. TicketPlans.vue
**修改**:
- ✅ 修復 `facilityName` → `facility`
- ✅ 添加 `getFacilityName()` 方法

---

## 🧪 測試驗證

### 測試步驟

1. **登入系統**
   ```
   訪問 http://localhost:5174/login
   登入帳號
   ```

2. **查看點數**
   ```
   訪問 http://localhost:5174/points
   確認實際點數餘額（例如：150 點）
   ```

3. **測試購買對話框**
   ```
   訪問 http://localhost:5174/plans
   點擊任一方案的「立即購買」
   
   ✅ 檢查「可用點數」是否顯示實際餘額（150）
   ✅ 檢查場域是否顯示中文（🏋️ 健身房 或 🏊 游泳池）
   ✅ 檢查購買回饋點數是否正確計算
   ```

4. **測試點數折抵限制**
   ```
   方案價格：500 元
   可用點數：150 點
   
   ✅ 最多可折抵應為：150 點（不能超過可用點數）
   ✅ 實付金額 = 500 - 150 = 350 元
   ```

5. **測試點數不足情況**
   ```
   方案價格：100 元
   可用點數：50 點
   
   ✅ 最多可折抵應為：50 點
   ✅ 輸入 100 點時，自動限制為 50 點
   ```

---

## 📊 Console 輸出示例

### 正常情況
```
✅ 點數帳戶載入成功，餘額: 150
```

### 點數不足情況
```
✅ 點數帳戶載入成功，餘額: 0
```

### 載入失敗情況
```
❌ 載入點數帳戶失敗: Error: ...
```

---

## ⚠️ 注意事項

### 1. 後端 API 依賴
確保後端 `/api/v1/point-accounts/my-account` API 正常運作：
- ✅ 返回格式: `{ code: 200, apiData: { balance: 150 } }`
- ✅ 需要 JWT 認證
- ✅ 只返回當前會員的點數帳戶

### 2. 回饋比例
後端應在票券方案 API 中返回 `rewardRateValue`：
```json
{
  "id": 1,
  "title": "健身房單月券",
  "price": 500,
  "facility": "GYM",
  "rewardRateValue": 0.2,  // ← 這個欄位
  ...
}
```

如果後端沒有返回，前端會使用預設值 `0.2` (20%)。

### 3. 小數處理
- **可用點數**: 使用 `Math.floor()` 向下取整（只能折抵整數點數）
- **購買回饋**: 使用 `toFixed(1)` 保留一位小數

---

## ✅ 完成檢查表

- [x] 修復 `facilityName` 欄位錯誤
- [x] 添加場域名稱轉換方法
- [x] 實現真實點數帳戶載入
- [x] 使用實際回饋比例計算
- [x] 添加點數載入失敗處理
- [x] 添加 Console 除錯輸出
- [x] 每次打開對話框時重新載入點數
- [x] 驗證編譯無錯誤

---

## 🎉 結論

**所有前端幻覺和假設值問題已完全修復！**

現在的實現：
- ✅ 使用真實的後端數據
- ✅ 正確的欄位名稱
- ✅ 實際的點數餘額
- ✅ 真實的回饋比例
- ✅ 完善的錯誤處理
- ✅ 友善的除錯日誌

**可以開始完整測試購買流程了！** 🚀

---

**修復時間**: 2025-12-30  
**影響範圍**: 前端購買功能  
**風險等級**: 低（僅修復顯示和數據來源）

