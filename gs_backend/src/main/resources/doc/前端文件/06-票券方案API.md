# 票券方案 API

## 📋 API 清單

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| GET | `/ticket-plans` | 查詢所有上架方案 | 公開 |
| GET | `/ticket-plans/facility/{facility}` | 查詢特定場域方案 | 公開 |
| GET | `/ticket-plans/{planId}` | 查詢方案詳情 | 公開 |

---

## 1️⃣ 查詢所有上架方案

### 請求

```http
GET /api/v1/ticket-plans
```

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": [
    {
      "id": 1,
      "facilityName": "健身房",
      "title": "健身房月票",
      "period": 30,
      "price": 1000,
      "rewardRateTitle": "健身房計時回饋（每分鐘0.2點）",
      "status": "ACTIVE",
      "createdTime": "2025-01-01T10:00:00",
      "updatedTime": "2025-01-01T10:00:00"
    },
    {
      "id": 2,
      "facilityName": "游泳池",
      "title": "游泳池月票",
      "period": 30,
      "price": 800,
      "rewardRateTitle": "游泳池計時回饋（每分鐘0.3點）",
      "status": "ACTIVE",
      "createdTime": "2025-01-01T10:00:00",
      "updatedTime": "2025-01-01T10:00:00"
    }
  ]
}
```

### 回應欄位說明

| 欄位 | 類型 | 說明 |
|------|------|------|
| id | number | 方案 ID |
| facilityName | string | 場域名稱（健身房/游泳池） |
| title | string | 方案名稱 |
| period | number | 有效天數 |
| price | number | 價格（元） |
| rewardRateTitle | string | 回饋比率說明 |
| status | string | 狀態（ACTIVE/INACTIVE） |
| createdTime | string | 建立時間 |
| updatedTime | string | 更新時間 |

### 前端範例

```typescript
interface TicketPlan {
  id: number;
  facilityName: string;
  title: string;
  period: number;
  price: number;
  rewardRateTitle: string;
  status: string;
  createdTime: string;
  updatedTime: string;
}

const fetchAllPlans = async (): Promise<TicketPlan[]> => {
  try {
    const response = await api.get<ApiResponse<TicketPlan[]>>('/ticket-plans');
    
    if (response.data.code === 200) {
      return response.data.apiData;
    }
    return [];
  } catch (error) {
    console.error('載入方案失敗', error);
    return [];
  }
};

// React 組件範例
import { useState, useEffect } from 'react';

function TicketPlanList() {
  const [plans, setPlans] = useState<TicketPlan[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchAllPlans().then(data => {
      setPlans(data);
      setLoading(false);
    });
  }, []);

  if (loading) return <div>載入中...</div>;

  return (
    <div className="plan-list">
      {plans.map(plan => (
        <div key={plan.id} className="plan-card">
          <h3>{plan.title}</h3>
          <p className="facility">{plan.facilityName}</p>
          <p className="period">有效期：{plan.period} 天</p>
          <p className="price">NT$ {plan.price}</p>
          <p className="reward">{plan.rewardRateTitle}</p>
          <button onClick={() => handleBuy(plan.id)}>
            購買
          </button>
        </div>
      ))}
    </div>
  );
}
```

---

## 2️⃣ 查詢特定場域方案

### 請求

```http
GET /api/v1/ticket-plans/facility/{facility}
```

### 路徑參數

| 參數 | 類型 | 說明 |
|------|------|------|
| facility | string | 場域類型（GYM 或 SWIM） |

### 範例

```http
GET /api/v1/ticket-plans/facility/GYM
```

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": [
    {
      "id": 1,
      "facilityName": "健身房",
      "title": "健身房月票",
      "period": 30,
      "price": 1000,
      "rewardRateTitle": "健身房計時回饋（每分鐘0.2點）",
      "status": "ACTIVE",
      "createdTime": "2025-01-01T10:00:00",
      "updatedTime": "2025-01-01T10:00:00"
    },
    {
      "id": 3,
      "facilityName": "健身房",
      "title": "健身房季票",
      "period": 90,
      "price": 2700,
      "rewardRateTitle": "健身房計時回饋（每分鐘0.2點）",
      "status": "ACTIVE",
      "createdTime": "2025-01-01T10:00:00",
      "updatedTime": "2025-01-01T10:00:00"
    }
  ]
}
```

### 前端範例

```typescript
const fetchPlansByFacility = async (facility: 'GYM' | 'SWIM'): Promise<TicketPlan[]> => {
  try {
    const response = await api.get<ApiResponse<TicketPlan[]>>(
      `/ticket-plans/facility/${facility}`
    );
    
    if (response.data.code === 200) {
      return response.data.apiData;
    }
    return [];
  } catch (error) {
    console.error('載入方案失敗', error);
    return [];
  }
};

// Vue 3 組件範例
import { ref, onMounted } from 'vue';

const facility = ref<'GYM' | 'SWIM'>('GYM');
const plans = ref<TicketPlan[]>([]);

const loadPlans = async () => {
  plans.value = await fetchPlansByFacility(facility.value);
};

onMounted(() => {
  loadPlans();
});

// 場域切換
const changeFacility = (newFacility: 'GYM' | 'SWIM') => {
  facility.value = newFacility;
  loadPlans();
};
```

---

## 3️⃣ 查詢方案詳情

### 請求

```http
GET /api/v1/ticket-plans/{planId}
```

### 路徑參數

| 參數 | 類型 | 說明 |
|------|------|------|
| planId | number | 方案 ID |

### 範例

```http
GET /api/v1/ticket-plans/1
```

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": 1,
    "facilityName": "健身房",
    "title": "健身房月票",
    "period": 30,
    "price": 1000,
    "rewardRateTitle": "健身房計時回饋（每分鐘0.2點）",
    "status": "ACTIVE",
    "createdTime": "2025-01-01T10:00:00",
    "updatedTime": "2025-01-01T10:00:00"
  }
}
```

### 錯誤回應

#### 404 - 方案不存在
```json
{
  "code": 404,
  "message": "方案不存在",
  "data": null
}
```

### 前端範例

```typescript
const fetchPlanDetail = async (planId: number): Promise<TicketPlan | null> => {
  try {
    const response = await api.get<ApiResponse<TicketPlan>>(
      `/ticket-plans/${planId}`
    );
    
    if (response.data.code === 200) {
      return response.data.apiData;
    }
    return null;
  } catch (error) {
    console.error('載入方案詳情失敗', error);
    return null;
  }
};

// React 方案詳情頁面
import { useParams } from 'react-router-dom';

function PlanDetailPage() {
  const { planId } = useParams<{ planId: string }>();
  const [plan, setPlan] = useState<TicketPlan | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (planId) {
      fetchPlanDetail(Number(planId)).then(data => {
        setPlan(data);
        setLoading(false);
      });
    }
  }, [planId]);

  if (loading) return <div>載入中...</div>;
  if (!plan) return <div>方案不存在</div>;

  return (
    <div className="plan-detail">
      <h1>{plan.title}</h1>
      <div className="info">
        <p>場域：{plan.facilityName}</p>
        <p>有效期：{plan.period} 天</p>
        <p className="price">價格：NT$ {plan.price}</p>
        <p className="reward">{plan.rewardRateTitle}</p>
      </div>
      <button onClick={() => handleBuy(plan.id)}>
        立即購買
      </button>
    </div>
  );
}
```

---

## 🎨 完整 UI 範例

### 方案列表頁面（含篩選）

```typescript
import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';

type FacilityFilter = 'ALL' | 'GYM' | 'SWIM';

function TicketPlansPage() {
  const navigate = useNavigate();
  const [plans, setPlans] = useState<TicketPlan[]>([]);
  const [filter, setFilter] = useState<FacilityFilter>('ALL');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadPlans();
  }, [filter]);

  const loadPlans = async () => {
    setLoading(true);
    try {
      let data: TicketPlan[];
      
      if (filter === 'ALL') {
        data = await fetchAllPlans();
      } else {
        data = await fetchPlansByFacility(filter);
      }
      
      setPlans(data);
    } finally {
      setLoading(false);
    }
  };

  const handleBuy = (planId: number) => {
    navigate(`/order/create?planId=${planId}`);
  };

  return (
    <div className="ticket-plans-page">
      <h1>購買票券</h1>
      
      {/* 場域篩選 */}
      <div className="filter-tabs">
        <button 
          className={filter === 'ALL' ? 'active' : ''}
          onClick={() => setFilter('ALL')}
        >
          全部方案
        </button>
        <button 
          className={filter === 'GYM' ? 'active' : ''}
          onClick={() => setFilter('GYM')}
        >
          健身房
        </button>
        <button 
          className={filter === 'SWIM' ? 'active' : ''}
          onClick={() => setFilter('SWIM')}
        >
          游泳池
        </button>
      </div>

      {/* 方案列表 */}
      {loading ? (
        <div className="loading">載入中...</div>
      ) : plans.length === 0 ? (
        <div className="empty">暫無方案</div>
      ) : (
        <div className="plan-grid">
          {plans.map(plan => (
            <div key={plan.id} className="plan-card">
              <div className="facility-badge">{plan.facilityName}</div>
              <h3>{plan.title}</h3>
              <div className="plan-info">
                <div className="period">
                  <span className="label">有效期</span>
                  <span className="value">{plan.period} 天</span>
                </div>
                <div className="price">
                  <span className="label">價格</span>
                  <span className="value">NT$ {plan.price}</span>
                </div>
              </div>
              <p className="reward">{plan.rewardRateTitle}</p>
              <button 
                className="buy-button"
                onClick={() => handleBuy(plan.id)}
              >
                立即購買
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default TicketPlansPage;
```

### CSS 樣式範例

```css
.ticket-plans-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.filter-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.filter-tabs button {
  padding: 10px 20px;
  border: 1px solid #ddd;
  background: white;
  cursor: pointer;
  border-radius: 5px;
}

.filter-tabs button.active {
  background: #007bff;
  color: white;
  border-color: #007bff;
}

.plan-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.plan-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  background: white;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.facility-badge {
  display: inline-block;
  padding: 5px 10px;
  background: #e9ecef;
  border-radius: 4px;
  font-size: 12px;
  margin-bottom: 10px;
}

.plan-card h3 {
  margin: 10px 0;
  font-size: 20px;
}

.plan-info {
  display: flex;
  justify-content: space-between;
  margin: 15px 0;
}

.price .value {
  font-size: 24px;
  font-weight: bold;
  color: #007bff;
}

.reward {
  font-size: 14px;
  color: #666;
  margin: 10px 0;
}

.buy-button {
  width: 100%;
  padding: 12px;
  background: #007bff;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 16px;
}

.buy-button:hover {
  background: #0056b3;
}
```

---

## 📝 使用場景

### 場景 1：首頁展示熱門方案
```typescript
const [popularPlans, setPopularPlans] = useState<TicketPlan[]>([]);

useEffect(() => {
  fetchAllPlans().then(plans => {
    // 只顯示前 3 個
    setPopularPlans(plans.slice(0, 3));
  });
}, []);
```

### 場景 2：價格排序
```typescript
const [sortedPlans, setSortedPlans] = useState<TicketPlan[]>([]);

const sortByPrice = (ascending: boolean) => {
  const sorted = [...plans].sort((a, b) => 
    ascending ? a.price - b.price : b.price - a.price
  );
  setSortedPlans(sorted);
};
```

### 場景 3：搜尋方案
```typescript
const [searchTerm, setSearchTerm] = useState('');

const filteredPlans = plans.filter(plan => 
  plan.title.toLowerCase().includes(searchTerm.toLowerCase())
);
```

---

## ⚠️ 注意事項

1. **方案狀態**
   - 只顯示 `ACTIVE` 狀態的方案
   - 後端已自動過濾 `INACTIVE` 方案

2. **場域類型**
   - `GYM` - 健身房
   - `SWIM` - 游泳池
   - 大小寫敏感

3. **價格顯示**
   - 價格單位：新台幣（元）
   - 建議格式化：`NT$ 1,000`

4. **有效期說明**
   - period 單位：天
   - 從付款完成日起算

5. **回饋比率**
   - 僅供參考顯示
   - 實際回饋以離場時計算為準

---

**文檔版本：** v1.0  
**最後更新：** 2025-12-01

