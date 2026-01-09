<template>
  <div class="orders-page">
    <h1>我的訂單</h1>

    <div class="filter-tabs">
      <button :class="{ active: statusFilter === null }" @click="statusFilter = null">
        全部
      </button>
      <button :class="{ active: statusFilter === 'PENDING' }" @click="statusFilter = 'PENDING'">
        待付款
      </button>
      <button :class="{ active: statusFilter === 'PAID' }" @click="statusFilter = 'PAID'">
        已付款
      </button>
      <button :class="{ active: statusFilter === 'CANCELLED' }" @click="statusFilter = 'CANCELLED'">
        已取消
      </button>
    </div>

    <div v-if="loading" class="loading">載入中...</div>

    <div v-else-if="filteredOrders.length === 0" class="empty-state">
      <p>尚無訂單記錄</p>
      <RouterLink to="/plans" class="btn btn-primary">購買票券</RouterLink>
    </div>

    <div v-else class="order-list">
      <div v-for="order in filteredOrders" :key="order.orderId" class="order-card">
        <div class="order-header">
          <span class="order-no">訂單編號 : {{ order.orderId }}</span>
          <span :class="['status-badge', `status-${order.status.toLowerCase()}`]">
            {{ getStatusLabel(order.status) }}
          </span>
        </div>

        <div class="order-body">
          <h3>{{ order.ticketPlanTitle }}</h3>
          <div class="price-info">
            <div class="price-row">
              <span>原價</span>
              <span>NT$ {{ order.originPrice }}</span>
            </div>
            <div class="price-row" v-if="order.pointRedeemed > 0">
              <span>點數折抵</span>
              <span class="discount">-{{ order.pointRedeemed }} 點</span>
            </div>
            <div class="price-row final">
              <span>實付金額</span>
              <span>NT$ {{ order.finalAmount }}</span>
            </div>
          </div>
          <p class="time">{{ formatTime(order.createdTime) }}</p>
        </div>

        <div class="order-footer" v-if="order.status === 'PENDING'">
          <button @click="handleCancel(order)" class="btn btn-danger">
            取消訂單
          </button>
          <button v-if="order.paymentUrl" @click="handlePay(order)" class="btn btn-primary">
            前往付款
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getMyOrdersList, cancelOrder } from '@/api/order'

const orders = ref([])
const statusFilter = ref(null)
const loading = ref(true)

const filteredOrders = computed(() => {
  if (!statusFilter.value) {
    return orders.value
  }
  return orders.value.filter(order => order.status === statusFilter.value)
})

const loadOrders = async () => {
  loading.value = true
  try {
    const params = statusFilter.value ? { status: statusFilter.value } : {}
    const response = await getMyOrdersList(params)
    if (response.data.code === 200) {
      orders.value = response.data.apiData
    }
  } catch (error) {
    console.error('載入訂單失敗', error)
  } finally {
    loading.value = false
  }
}

const getStatusLabel = (status) => {
  const labels = {
    'PENDING': '待付款',
    'PAID': '已付款',
    'CANCELLED': '已取消'
  }
  return labels[status] || status
}

const formatTime = (time) => {
  return new Date(time).toLocaleString('zh-TW')
}

const handleCancel = async (order) => {
  if (!confirm('確定要取消此訂單嗎？折抵的點數將會退還。')) return

  try {
    const response = await cancelOrder(order.orderId)
    if (response.data.code === 200) {
      alert('訂單已取消')
      loadOrders()
    }
  } catch (error) {
    alert(error.response?.data?.message || '取消失敗')
  }
}

const handlePay = (order) => {
  window.location.href = order.paymentUrl
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.orders-page {
  max-width: 800px;
  margin: 0 auto;
}

.filter-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.filter-tabs button {
  padding: 8px 16px;
  border: 1px solid #ddd;
  background: white;
  cursor: pointer;
  border-radius: 4px;
}

.filter-tabs button.active {
  background: #007bff;
  color: white;
  border-color: #007bff;
}

.order-list {
  display: grid;
  gap: 20px;
}

.order-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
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

.order-body h3 {
  margin-bottom: 15px;
}

.price-info {
  margin: 15px 0;
}

.price-row {
  display: flex;
  justify-content: space-between;
  margin: 8px 0;
}

.price-row.final {
  font-size: 18px;
  font-weight: bold;
  color: #007bff;
  padding-top: 8px;
  border-top: 1px solid #eee;
}

.discount {
  color: #dc3545;
}

.time {
  font-size: 12px;
  color: #999;
  margin-top: 10px;
}

.order-footer {
  display: flex;
  gap: 10px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.order-footer .btn {
  flex: 1;
}
</style>

