<template>
  <div class="payment-result-page">
    <div v-if="loading" class="loading-container">
      <div class="spinner"></div>
      <h2>處理中...</h2>
      <p>正在確認您的付款狀態，請稍候</p>
    </div>

    <div v-else-if="success" class="success-container">
      <div class="success-icon">✓</div>
      <h2>付款成功！</h2>
      <p>您的票券已生成，感謝您的購買</p>
      <div class="actions">
        <button @click="goToMyTickets" class="btn btn-primary">
          查看我的票券
        </button>
        <button @click="goToPlans" class="btn btn-secondary">
          繼續購買
        </button>
      </div>
    </div>

    <div v-else class="failed-container">
      <div class="failed-icon">✗</div>
      <h2>付款失敗</h2>
      <p>{{ errorMessage }}</p>
      <div class="actions">
        <button @click="goToOrders" class="btn btn-secondary">
          查看訂單
        </button>
        <button @click="goToPlans" class="btn btn-primary">
          重新購買
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getOrderDetail } from '@/api/order'

const router = useRouter()
const route = useRoute()

const loading = ref(true)
const success = ref(false)
const errorMessage = ref('付款處理失敗，請聯繫客服')

onMounted(async () => {
  console.log('💳 支付結果頁面載入')

  // 從 URL 參數獲取訂單 ID（需要在綠界回調 URL 中添加）
  const orderId = route.query.orderId
  console.log('📋 訂單 ID:', orderId)

  if (!orderId) {
    loading.value = false
    success.value = false
    errorMessage.value = '無效的訪問'
    console.error('❌ 缺少訂單 ID')
    return
  }

  // 輪詢查詢訂單狀態（最多 5 次，每次間隔 3 秒）
  let attempts = 0
  const maxAttempts = 5

  const checkOrderStatus = async () => {
    attempts++
    console.log(`🔍 查詢訂單狀態 (第 ${attempts}/${maxAttempts} 次)`)

    try {
      const response = await getOrderDetail(orderId)
      console.log('📥 訂單查詢回應:', response.data)

      if (response.data.code === 200) {
        const order = response.data.apiData
        console.log('📊 訂單狀態:', order.status)

        if (order.status === 'PAID') {
          // 付款成功
          console.log('✅ 付款成功！')
          success.value = true
          loading.value = false
          return true
        } else if (order.status === 'PENDING' && attempts < maxAttempts) {
          // 仍在處理中，繼續等待
          console.log('⏳ 訂單仍在處理中，3 秒後重試...')
          await new Promise(resolve => setTimeout(resolve, 3000))
          return await checkOrderStatus() // 遞迴重試
        } else if (order.status === 'PENDING') {
          // 超過重試次數仍為 PENDING
          console.log('⚠️ 超過重試次數，訂單仍為 PENDING')
          errorMessage.value = '付款處理中，請稍後至「我的訂單」查看狀態'
          success.value = false
          loading.value = false
          return false
        } else {
          // CANCELLED 或其他狀態
          console.log('❌ 訂單狀態異常:', order.status)
          errorMessage.value = `訂單狀態：${order.status}`
          success.value = false
          loading.value = false
          return false
        }
      } else {
        console.error('❌ 查詢訂單失敗:', response.data.message)
        errorMessage.value = '無法查詢訂單狀態'
        success.value = false
        loading.value = false
        return false
      }
    } catch (error) {
      console.error('❌ 查詢訂單異常:', error)

      if (attempts < maxAttempts) {
        console.log('⏳ 3 秒後重試...')
        await new Promise(resolve => setTimeout(resolve, 3000))
        return await checkOrderStatus() // 遞迴重試
      } else {
        errorMessage.value = '查詢訂單失敗，請稍後至「我的訂單」查看'
        success.value = false
        loading.value = false
        return false
      }
    }
  }

  // 開始查詢（第一次立即執行）
  await checkOrderStatus()
})

const goToMyTickets = () => {
  router.push('/my-tickets')
}

const goToOrders = () => {
  router.push('/my-orders')
}

const goToPlans = () => {
  router.push('/plans')
}
</script>

<style scoped>
.payment-result-page {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}

.loading-container,
.success-container,
.failed-container {
  text-align: center;
  max-width: 500px;
  padding: 40px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.1);
}

.spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #007bff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.success-icon {
  width: 80px;
  height: 80px;
  line-height: 80px;
  background: #28a745;
  color: white;
  border-radius: 50%;
  font-size: 48px;
  margin: 0 auto 20px;
}

.failed-icon {
  width: 80px;
  height: 80px;
  line-height: 80px;
  background: #dc3545;
  color: white;
  border-radius: 50%;
  font-size: 48px;
  margin: 0 auto 20px;
}

h2 {
  margin: 20px 0 10px;
  font-size: 24px;
}

p {
  color: #666;
  margin-bottom: 30px;
}

.actions {
  display: flex;
  gap: 10px;
  justify-content: center;
}

.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s;
}

.btn-primary {
  background: #007bff;
  color: white;
}

.btn-primary:hover {
  background: #0056b3;
}

.btn-secondary {
  background: #6c757d;
  color: white;
}

.btn-secondary:hover {
  background: #545b62;
}
</style>

