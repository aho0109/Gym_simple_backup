# 訂單管理 API

## 📋 API 清單

| 方法 | 端點 | 說明 | 權限 |
|------|------|------|------|
| POST | `/ticket-orders` | 建立訂單 | 需登入 |
| GET | `/ticket-orders/my-orders` | 我的訂單（分頁） | 需登入 |
| GET | `/ticket-orders/my-orders/list` | 我的訂單（列表） | 需登入 |
| GET | `/ticket-orders/{orderId}` | 查詢訂單詳情 | 需登入 |
| POST | `/ticket-orders/{orderId}/cancel` | 取消訂單 | 需登入 |

---

## 1️⃣ 建立訂單

### 請求

```http
POST /api/v1/ticket-orders
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "ticketPlanId": 1,
  "pointRedeemed": 50
}
```

### 參數說明

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| ticketPlanId | number | ✅ | 票券方案 ID |
| pointRedeemed | number | ✅ | 使用點數折抵（0 表示不使用） |

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "orderId": 1,
    "orderNo": "ORD20251201001",
    "ticketPlanTitle": "健身房月票",
    "originalPrice": 1000,
    "pointRedeemed": 50,
    "amountToPay": 950,
    "status": "PENDING",
    "paymentUrl": "https://payment-stage.ecpay.com.tw/Cashier/AioCheckOut/V5?MerchantID=...",
    "expireTime": "2025-12-01T10:15:00",
    "createdTime": "2025-12-01T10:00:00"
  }
}
```

### 回應欄位說明

| 欄位 | 類型 | 說明 |
|------|------|------|
| orderId | number | 訂單 ID |
| orderNo | string | 訂單編號 |
| ticketPlanTitle | string | 票券方案名稱 |
| originalPrice | number | 原價 |
| pointRedeemed | number | 使用點數 |
| amountToPay | number | 實付金額 |
| status | string | 訂單狀態（PENDING/PAID/CANCELLED） |
| paymentUrl | string | 綠界付款 URL（金額為 0 時為 null） |
| expireTime | string | 訂單過期時間（15 分鐘） |
| createdTime | string | 建立時間 |

### 錯誤回應

#### 400 - 方案不存在
```json
{
  "code": 400,
  "message": "票券方案不存在",
  "data": null
}
```

#### 400 - 點數不足
```json
{
  "code": 400,
  "message": "點數餘額不足",
  "data": null
}
```

#### 400 - 點數超過訂單金額
```json
{
  "code": 400,
  "message": "折抵點數不可超過訂單金額",
  "data": null
}
```

### 前端範例

```typescript
interface CreateOrderRequest {
  ticketPlanId: number;
  pointRedeemed: number;
}

interface OrderResponse {
  orderId: number;
  orderNo: string;
  ticketPlanTitle: string;
  originalPrice: number;
  pointRedeemed: number;
  amountToPay: number;
  status: string;
  paymentUrl: string | null;
  expireTime: string;
  createdTime: string;
}

const createOrder = async (request: CreateOrderRequest): Promise<OrderResponse | null> => {
  try {
    const response = await api.post<ApiResponse<OrderResponse>>(
      '/ticket-orders',
      request
    );
    
    if (response.data.code === 200) {
      return response.data.apiData;
    } else {
      alert(response.data.message);
      return null;
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '建立訂單失敗');
    return null;
  }
};

// React 建立訂單頁面
import { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';

function CreateOrderPage() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const planId = searchParams.get('planId');

  const [plan, setPlan] = useState<TicketPlan | null>(null);
  const [pointAccount, setPointAccount] = useState<PointAccount | null>(null);
  const [pointRedeemed, setPointRedeemed] = useState(0);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (planId) {
      fetchPlanDetail();
      fetchPointAccount();
    }
  }, [planId]);

  const fetchPlanDetail = async () => {
    const response = await api.get(`/ticket-plans/${planId}`);
    if (response.data.code === 200) {
      setPlan(response.data.apiData);
    }
  };

  const fetchPointAccount = async () => {
    const response = await api.get('/point-accounts/my-account');
    if (response.data.code === 200) {
      setPointAccount(response.data.apiData);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!plan) return;

    setLoading(true);
    try {
      const order = await createOrder({
        ticketPlanId: plan.id,
        pointRedeemed
      });

      if (order) {
        if (order.amountToPay === 0) {
          alert('訂單建立成功！');
          navigate('/my-tickets');
        } else {
          window.location.href = order.paymentUrl!;
        }
      }
    } finally {
      setLoading(false);
    }
  };

  if (!plan) return <div>載入中...</div>;

  const finalPrice = plan.price - pointRedeemed;

  return (
    <div className="create-order-page">
      <h1>確認訂單</h1>
      
      <div className="order-summary">
        <h2>{plan.title}</h2>
        <p className="facility">{plan.facilityName}</p>
        <p className="period">有效期：{plan.period} 天</p>
        <p className="original-price">原價：NT$ {plan.price}</p>
        
        {pointAccount && pointAccount.balance > 0 && (
          <div className="point-section">
            <label>使用點數折抵</label>
            <p className="available">可用點數：{pointAccount.balance} 點</p>
            <input
              type="number"
              min="0"
              max={Math.min(pointAccount.balance, plan.price)}
              value={pointRedeemed}
              onChange={e => setPointRedeemed(Number(e.target.value))}
              placeholder="輸入要使用的點數"
            />
          </div>
        )}
        
        <div className="final-price">
          <span>實付金額：</span>
          <span className="amount">NT$ {finalPrice}</span>
        </div>
      </div>

      <form onSubmit={handleSubmit}>
        <button type="submit" disabled={loading} className="submit-btn">
          {loading ? '處理中...' : '確認購買'}
        </button>
      </form>
    </div>
  );
}
```

---

## 2️⃣ 查詢我的訂單（分頁）

### 請求

```http
GET /api/v1/ticket-orders/my-orders?page=0&size=20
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
        "orderId": 1,
        "orderNo": "ORD20251201001",
        "ticketPlanTitle": "健身房月票",
        "originalPrice": 1000,
        "pointRedeemed": 50,
        "amountToPay": 950,
        "status": "PAID",
        "expireTime": "2025-12-01T10:15:00",
        "createdTime": "2025-12-01T10:00:00"
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 20
    },
    "totalPages": 1,
    "totalElements": 1,
    "number": 0,
    "size": 20,
    "first": true,
    "last": true,
    "empty": false
  }
}
```

### 前端範例

```typescript
function MyOrdersPage() {
  const [orders, setOrders] = useState<OrderResponse[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadOrders();
  }, [page]);

  const loadOrders = async () => {
    setLoading(true);
    try {
      const response = await api.get('/ticket-orders/my-orders', {
        params: { page, size: 20 }
      });
      
      if (response.data.code === 200) {
        setOrders(response.data.apiData.content);
        setTotalPages(response.data.apiData.totalPages);
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="my-orders-page">
      <h1>我的訂單</h1>
      
      {loading ? (
        <div className="loading">載入中...</div>
      ) : orders.length === 0 ? (
        <div className="empty">尚無訂單記錄</div>
      ) : (
        <>
          <div className="order-list">
            {orders.map(order => (
              <OrderCard key={order.orderId} order={order} onRefresh={loadOrders} />
            ))}
          </div>
          
          <div className="pagination">
            <button 
              disabled={page === 0}
              onClick={() => setPage(page - 1)}
            >
              上一頁
            </button>
            <span>第 {page + 1} / {totalPages} 頁</span>
            <button 
              disabled={page >= totalPages - 1}
              onClick={() => setPage(page + 1)}
            >
              下一頁
            </button>
          </div>
        </>
      )}
    </div>
  );
}
```

---

## 3️⃣ 查詢我的訂單（列表，支援狀態篩選）

### 請求

```http
GET /api/v1/ticket-orders/my-orders/list?status=PENDING
Authorization: Bearer {accessToken}
```

### 查詢參數

| 參數 | 類型 | 必填 | 說明 |
|------|------|------|------|
| status | string | ❌ | 訂單狀態（PENDING/PAID/CANCELLED） |

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": [
    {
      "orderId": 2,
      "orderNo": "ORD20251201002",
      "ticketPlanTitle": "游泳池月票",
      "originalPrice": 800,
      "pointRedeemed": 0,
      "amountToPay": 800,
      "status": "PENDING",
      "expireTime": "2025-12-01T11:15:00",
      "createdTime": "2025-12-01T11:00:00"
    }
  ]
}
```

### 前端範例

```typescript
type OrderStatus = 'PENDING' | 'PAID' | 'CANCELLED' | null;

function OrderFilterPage() {
  const [status, setStatus] = useState<OrderStatus>(null);
  const [orders, setOrders] = useState<OrderResponse[]>([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadOrders();
  }, [status]);

  const loadOrders = async () => {
    setLoading(true);
    try {
      const params = status ? { status } : {};
      const response = await api.get('/ticket-orders/my-orders/list', { params });
      
      if (response.data.code === 200) {
        setOrders(response.data.apiData);
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="order-filter-page">
      <div className="filter-tabs">
        <button 
          className={status === null ? 'active' : ''}
          onClick={() => setStatus(null)}
        >
          全部訂單
        </button>
        <button 
          className={status === 'PENDING' ? 'active' : ''}
          onClick={() => setStatus('PENDING')}
        >
          待付款
        </button>
        <button 
          className={status === 'PAID' ? 'active' : ''}
          onClick={() => setStatus('PAID')}
        >
          已付款
        </button>
        <button 
          className={status === 'CANCELLED' ? 'active' : ''}
          onClick={() => setStatus('CANCELLED')}
        >
          已取消
        </button>
      </div>

      {loading ? (
        <div>載入中...</div>
      ) : (
        <div className="order-list">
          {orders.map(order => (
            <OrderCard key={order.orderId} order={order} onRefresh={loadOrders} />
          ))}
        </div>
      )}
    </div>
  );
}
```

---

## 4️⃣ 查詢訂單詳情

### 請求

```http
GET /api/v1/ticket-orders/{orderId}
Authorization: Bearer {accessToken}
```

### 路徑參數

| 參數 | 類型 | 說明 |
|------|------|------|
| orderId | number | 訂單 ID |

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "orderId": 1,
    "orderNo": "ORD20251201001",
    "ticketPlanTitle": "健身房月票",
    "originalPrice": 1000,
    "pointRedeemed": 50,
    "amountToPay": 950,
    "status": "PAID",
    "paymentUrl": null,
    "expireTime": "2025-12-01T10:15:00",
    "createdTime": "2025-12-01T10:00:00"
  }
}
```

### 錯誤回應

#### 403 - 非訂單所有者
```json
{
  "code": 403,
  "message": "無權訪問此訂單",
  "data": null
}
```

#### 404 - 訂單不存在
```json
{
  "code": 404,
  "message": "訂單不存在",
  "data": null
}
```

### 前端範例

```typescript
function OrderDetailPage() {
  const { orderId } = useParams<{ orderId: string }>();
  const [order, setOrder] = useState<OrderResponse | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadOrderDetail();
  }, [orderId]);

  const loadOrderDetail = async () => {
    try {
      const response = await api.get(`/ticket-orders/${orderId}`);
      if (response.data.code === 200) {
        setOrder(response.data.apiData);
      }
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div>載入中...</div>;
  if (!order) return <div>訂單不存在</div>;

  return (
    <div className="order-detail-page">
      <h1>訂單詳情</h1>
      
      <div className="order-info">
        <div className="header">
          <span className="order-no">{order.orderNo}</span>
          <span className={`status ${order.status.toLowerCase()}`}>
            {getStatusLabel(order.status)}
          </span>
        </div>

        <div className="content">
          <h2>{order.ticketPlanTitle}</h2>
          <div className="price-info">
            <p>原價：NT$ {order.originalPrice}</p>
            {order.pointRedeemed > 0 && (
              <p className="discount">點數折抵：-{order.pointRedeemed} 點</p>
            )}
            <p className="final">實付金額：NT$ {order.amountToPay}</p>
          </div>
          <p className="time">建立時間：{formatDateTime(order.createdTime)}</p>
          {order.status === 'PENDING' && (
            <p className="expire">過期時間：{formatDateTime(order.expireTime)}</p>
          )}
        </div>
      </div>
    </div>
  );
}

function getStatusLabel(status: string): string {
  const labels: Record<string, string> = {
    'PENDING': '待付款',
    'PAID': '已付款',
    'CANCELLED': '已取消'
  };
  return labels[status] || status;
}
```

---

## 5️⃣ 取消訂單

### 請求

```http
POST /api/v1/ticket-orders/{orderId}/cancel
Authorization: Bearer {accessToken}
```

### 路徑參數

| 參數 | 類型 | 說明 |
|------|------|------|
| orderId | number | 訂單 ID |

### 成功回應 (200)

```json
{
  "code": 200,
  "message": "Success",
  "data": "訂單已取消，點數已退還"
}
```

### 錯誤回應

#### 400 - 訂單狀態不允許取消
```json
{
  "code": 400,
  "message": "只能取消 PENDING 狀態的訂單",
  "data": null
}
```

#### 403 - 非訂單所有者
```json
{
  "code": 403,
  "message": "無權取消此訂單",
  "data": null
}
```

### 前端範例

```typescript
const cancelOrder = async (orderId: number): Promise<boolean> => {
  if (!confirm('確定要取消此訂單嗎？使用的點數將會退還。')) {
    return false;
  }

  try {
    const response = await api.post(`/ticket-orders/${orderId}/cancel`);
    
    if (response.data.code === 200) {
      alert('訂單已取消，點數已退還');
      return true;
    } else {
      alert(response.data.message);
      return false;
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '取消訂單失敗');
    return false;
  }
};

// 訂單卡片組件
function OrderCard({ order, onRefresh }: { order: OrderResponse; onRefresh: () => void }) {
  const navigate = useNavigate();

  const handleCancel = async () => {
    const success = await cancelOrder(order.orderId);
    if (success) {
      onRefresh();
    }
  };

  const handleViewDetail = () => {
    navigate(`/orders/${order.orderId}`);
  };

  return (
    <div className="order-card">
      <div className="card-header">
        <span className="order-no">{order.orderNo}</span>
        <span className={`status-badge status-${order.status.toLowerCase()}`}>
          {getStatusLabel(order.status)}
        </span>
      </div>

      <div className="card-body">
        <h3>{order.ticketPlanTitle}</h3>
        <div className="price-details">
          <p>原價：NT$ {order.originalPrice}</p>
          {order.pointRedeemed > 0 && (
            <p className="discount">點數折抵：-{order.pointRedeemed} 點</p>
          )}
          <p className="final-price">實付：NT$ {order.amountToPay}</p>
        </div>
        <p className="created-time">{formatDateTime(order.createdTime)}</p>
      </div>

      <div className="card-footer">
        <button onClick={handleViewDetail} className="detail-btn">
          查看詳情
        </button>
        {order.status === 'PENDING' && (
          <button onClick={handleCancel} className="cancel-btn">
            取消訂單
          </button>
        )}
      </div>
    </div>
  );
}
```

---

## 📊 訂單狀態流程圖

```
建立訂單
   ↓
PENDING (待付款)
   ↓
   ├─→ 付款完成 → PAID (已付款) → 產生票券
   │
   └─→ 取消訂單 / 15分鐘過期 → CANCELLED (已取消) → 退還點數
```

### 狀態說明

| 狀態 | 說明 | 可執行操作 | 自動處理 |
|------|------|-----------|---------|
| PENDING | 待付款 | 取消訂單 | 15 分鐘後自動取消 |
| PAID | 已付款 | 無 | 自動產生票券 |
| CANCELLED | 已取消 | 無 | 自動退還點數 |

---

## ⚠️ 重要注意事項

### 1. 訂單過期機制
- ✅ PENDING 訂單 15 分鐘後自動取消
- ✅ 後端排程器每 5 分鐘檢查一次
- ✅ 過期訂單自動退還點數

### 2. 點數折抵規則
- ✅ 1 點 = 1 元
- ✅ 折抵點數不可超過訂單金額
- ✅ 取消訂單後點數自動退還
- ✅ 點數餘額即時檢查

### 3. 0 元訂單處理
- ✅ 當 `amountToPay === 0` 時不需付款
- ✅ 訂單直接完成並產生票券
- ✅ `paymentUrl` 為 null
- ✅ 直接導向我的票券頁面

### 4. 綠界付款流程
- ✅ 前端導向 `paymentUrl`
- ✅ 使用者在綠界完成付款
- ✅ 綠界回調後端
- ✅ 訂單狀態自動變更為 PAID
- ✅ 自動產生票券
- ✅ 自動發放購票回饋點數

### 5. 安全性
- ✅ 只能操作自己的訂單
- ✅ 後端驗證訂單所有權
- ✅ 403 錯誤表示無權限

---

## 🎨 CSS 樣式範例

```css
/* 訂單卡片 */
.order-card {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  background: white;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.order-card .card-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.order-no {
  font-size: 14px;
  color: #666;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-pending {
  background: #fff3cd;
  color: #856404;
}

.status-paid {
  background: #d4edda;
  color: #155724;
}

.status-cancelled {
  background: #f8d7da;
  color: #721c24;
}

.card-body h3 {
  margin: 0 0 12px 0;
  font-size: 18px;
}

.price-details {
  margin: 12px 0;
}

.price-details .discount {
  color: #dc3545;
}

.price-details .final-price {
  font-size: 20px;
  font-weight: bold;
  color: #007bff;
  margin-top: 8px;
}

.card-footer {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.card-footer button {
  flex: 1;
  padding: 8px 16px;
  border-radius: 4px;
  border: none;
  cursor: pointer;
  font-size: 14px;
}

.detail-btn {
  background: #6c757d;
  color: white;
}

.cancel-btn {
  background: #dc3545;
  color: white;
}

/* 分頁 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 24px;
}

.pagination button {
  padding: 8px 16px;
  border: 1px solid #ddd;
  background: white;
  border-radius: 4px;
  cursor: pointer;
}

.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 狀態篩選 */
.filter-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.filter-tabs button {
  padding: 10px 20px;
  border: 1px solid #ddd;
  background: white;
  border-radius: 4px;
  cursor: pointer;
}

.filter-tabs button.active {
  background: #007bff;
  color: white;
  border-color: #007bff;
}
```

---

**文檔版本：** v1.0  
**最後更新：** 2025-12-01

