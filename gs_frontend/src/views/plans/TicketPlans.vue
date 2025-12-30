<template>
  <div class="plans-page">
    <h1>購買票券</h1>

    <div class="filter-tabs">
      <button
          :class="{ active: filter === 'ALL' }"
          @click="filter = 'ALL'"
      >全部方案</button>
      <button
          :class="{ active: filter === 'GYM' }"
          @click="filter = 'GYM'"
      >🏋️ 健身房</button>
      <button
          :class="{ active: filter === 'SWIM' }"
          @click="filter = 'SWIM'"
      >🏊 游泳池</button>
    </div>

    <div v-if="loading" class="loading">載入中...</div>

    <div v-else-if="filteredPlans.length === 0" class="empty-state">
      <p>暫無方案</p>
    </div>

    <div v-else class="plan-grid">
      <div v-for="plan in filteredPlans" :key="plan.id" class="plan-card">
        <div class="facility-badge">{{ getFacilityName(plan.facility) }}</div>
        <h3>{{ plan.title }}</h3>
        <div class="plan-info">
          <div class="info-item">
            <span class="label">有效期</span>
            <span class="value">{{ plan.period }} 天</span>
          </div>
          <div class="info-item">
            <span class="label">價格</span>
            <span class="value price">NT$ {{ plan.price }}</span>
          </div>
        </div>
        <p class="reward">{{ plan.rewardRateTitle }}</p>
        <button @click="handleBuy(plan)" class="btn btn-primary">
          立即購買
        </button>
      </div>
    </div>

    <!-- 購買確認對話框 -->
    <PurchaseModal
        :show="showPurchaseModal"
        :plan="selectedPlan"
        @close="showPurchaseModal = false"
        @confirm="handlePurchaseConfirm"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getAllPlans } from '@/api/ticketPlan'
import { createOrder, confirmZeroOrder } from '@/api/order'
import PurchaseModal from '@/components/PurchaseModal.vue'

const router = useRouter()
const authStore = useAuthStore()
const plans = ref([])
const filter = ref('ALL')
const loading = ref(true)
const showPurchaseModal = ref(false)
const selectedPlan = ref({})

const filteredPlans = computed(() => {
  if (filter.value === 'ALL') return plans.value
  return plans.value.filter(plan => plan && plan.facility === filter.value)
})

// 轉換場域代碼為中文名稱
const getFacilityName = (facility) => {
  const facilityMap = {
    'GYM': '🏋️ 健身房',
    'SWIM': '🏊 游泳池'
  }
  return facilityMap[facility] || facility
}

const loadPlans = async () => {
  loading.value = true
  try {
    const response = await getAllPlans()
    if (response.data.code === 200) {
      plans.value = response.data.apiData
    }
  } catch (error) {
    console.error('載入方案失敗', error)
    alert('載入方案失敗，請稍後再試')
  } finally {
    loading.value = false
  }
}

const handleBuy = (plan) => {
  if (!authStore.isLoggedIn) {
    alert('請先登入')
    router.push('/login')
    return
  }

  selectedPlan.value = plan
  showPurchaseModal.value = true
}

const handlePurchaseConfirm = async (orderData) => {
  console.log('=== 開始創建訂單 ===')
  console.log('訂單資料:', orderData)

  try {
    // 1. 創建訂單
    const response = await createOrder(orderData)
    console.log('訂單創建回應:', response.data)

    if (response.data.code === 200) {
      const orderResult = response.data.apiData
      showPurchaseModal.value = false

      // 2. 判斷支付方式
      if (orderResult.finalAmount === 0) {
        // 0 元訂單：直接確認
        await handleZeroAmountOrder(orderResult.orderId)
      } else {
        // 需要付款：跳轉綠界
        handleEcpayPayment(orderResult.paymentUrl, orderResult.orderId)
      }
    } else {
      alert(response.data.message || '訂單創建失敗')
    }
  } catch (error) {
    console.error('購買失敗:', error)
    const errorMsg = error.response?.data?.message || '購買失敗，請稍後再試'
    alert(errorMsg)
  }
}

/**
 * 處理 0 元訂單
 */
const handleZeroAmountOrder = async (orderId) => {
  console.log('💰 處理 0 元訂單:', orderId)

  try {
    const response = await confirmZeroOrder(orderId)
    console.log('0 元訂單確認回應:', response.data)

    if (response.data.code === 200) {
      alert('購買成功！')
      router.push('/my-tickets')
    } else {
      alert('訂單確認失敗')
    }
  } catch (error) {
    console.error('0 元訂單確認失敗:', error)
    alert('訂單確認失敗，請聯繫客服')
  }
}

/**
 * 處理綠界支付
 */
const handleEcpayPayment = (paymentFormHtml, orderId) => {
  console.log('🏦 跳轉綠界支付...')
  console.log('訂單 ID:', orderId)

  // 創建隱藏的容器並插入表單
  const formContainer = document.createElement('div')
  formContainer.style.display = 'none'
  formContainer.innerHTML = paymentFormHtml
  document.body.appendChild(formContainer)

  // 表單會自動提交（後端的 paymentUrl 包含自動提交的 script）
  // 如果沒有自動提交，手動觸發
  setTimeout(() => {
    const form = formContainer.querySelector('form')
    if (form) {
      console.log('✅ 手動提交表單')
      form.submit()
    }
  }, 100)
}

onMounted(() => {
  loadPlans()
})
</script>

<style scoped>
.plans-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

h1 {
  margin-bottom: 30px;
}

.filter-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 30px;
}

.filter-tabs button {
  padding: 10px 20px;
  border: 1px solid #ddd;
  background: white;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.3s;
}

.filter-tabs button:hover {
  border-color: #007bff;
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
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  transition: transform 0.3s;
}

.plan-card:hover {
  transform: translateY(-5px);
}

.facility-badge {
  display: inline-block;
  padding: 4px 12px;
  background: #e9ecef;
  border-radius: 12px;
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
  margin: 20px 0;
}

.info-item {
  display: flex;
  flex-direction: column;
}

.label {
  font-size: 12px;
  color: #666;
  margin-bottom: 5px;
}

.value {
  font-size: 18px;
  font-weight: bold;
}

.value.price {
  color: #007bff;
}

.reward {
  font-size: 14px;
  color: #666;
  margin: 10px 0;
  min-height: 40px;
}

.plan-card .btn {
  width: 100%;
  padding: 12px;
  background: #007bff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: background 0.3s;
}

.plan-card .btn:hover {
  background: #0056b3;
}

.loading, .empty-state {
  text-align: center;
  padding: 40px;
  color: #666;
}
</style>

