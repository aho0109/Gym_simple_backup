<template>
  <div class="points-page">
    <h1>我的點數</h1>

    <div class="point-account-card">
      <div class="balance-section">
        <p class="label">點數餘額</p>
        <p class="balance">{{ pointAccount?.balance || 0 }}</p>
        <p class="hint">點</p>
      </div>
    </div>

    <h2>點數異動記錄</h2>

    <div v-if="loading" class="loading">載入中...</div>

    <div v-else-if="logs.length === 0" class="empty-state">
      <p>尚無點數異動記錄</p>
    </div>

    <div v-else class="log-list">
      <div v-for="log in logs" :key="log.id" class="log-card">
        <div class="log-header">
          <span class="type">{{ getTypeLabel(log.type) }}</span>
          <span :class="['amount', log.amount > 0 ? 'positive' : 'negative']">
            {{ log.amount > 0 ? '+' : '' }}{{ log.amount }}
          </span>
        </div>
        <p class="description">{{ log.description }}</p>
        <div class="log-footer">
          <span class="time">{{ formatTime(log.createdTime) }}</span>
          <span class="log-balance">結餘：{{ log.balanceAfter }} 點</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyPointAccount } from '@/api/point'
import { getMyPointLogs } from '@/api/point'

const pointAccount = ref(null)
const logs = ref([])
const loading = ref(true)

const loadData = async () => {
  console.log('=== 開始載入點數資料 ===')
  loading.value = true
  try {
    // 載入點數帳戶
    console.log('正在請求點數帳戶...')
    const accountResponse = await getMyPointAccount()
    console.log('點數帳戶回應:', accountResponse)

    if (accountResponse.data.code === 200) {
      pointAccount.value = accountResponse.data.apiData
      console.log('點數帳戶載入成功:', pointAccount.value)
    } else {
      console.error('點數帳戶載入失敗:', accountResponse)
      console.error('點數帳戶載入失敗:', accountResponse.data.message)
    }

    // 載入異動記錄
    console.log('正在請求點數異動記錄...')
    const logsResponse = await getMyPointLogs({ page: 0, size: 50 })
    console.log('點數記錄回應:', logsResponse)

    if (logsResponse.data.code === 200) {
      logs.value = logsResponse.data.apiData.content
      console.log('點數記錄載入成功，共', logs.value.length, '筆')
    } else {
      console.error('點數記錄載入失敗:', logsResponse.data.message)
    }
  } catch (error) {
    console.error('載入點數資料失敗:', error)
    console.error('錯誤詳情:', error.response)
  } finally {
    loading.value = false
    console.log('=== 點數資料載入完成 ===')
  }
}

const getTypeLabel = (type) => {
  const labels = {
    'REWARD_PURCHASE': '購票回饋',
    'REWARD_ENTRY': '運動回饋',
    'IMPORT': '匯入',
    'EXPORT': '匯出',
    'REDEEM': '訂單折抵',
    'SYSTEM_ADJUSTMENT': '系統調整'
  }
  return labels[type] || type
}

const formatTime = (time) => {
  return new Date(time).toLocaleString('zh-TW')
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.points-page {
  max-width: 800px;
  margin: 0 auto;
}

.point-account-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 16px;
  padding: 40px;
  margin-bottom: 30px;
  text-align: center;
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.3);
}

.balance-section {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.balance-section .label {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.balance {
  font-size: 50px;
  font-weight: bold;
  margin: 10px 0;
}

.hint {
  font-size: 18px;
  opacity: 0.8;
}

.log-list {
  display: grid;
  gap: 15px;
}

.log-card {
  background: white;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.log-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

log-balance {
  font-size: 16px;
  font-weight: bold;
  margin: 10px 0;
}

.type {
  font-weight: 500;
  font-size: 16px;
}

.amount {
  font-size: 20px;
  font-weight: bold;
}

.amount.positive {
  color: #28a745;
}

.amount.negative {
  color: #dc3545;
}

.description {
  color: #666;
  font-size: 14px;
  margin: 10px 0;
}

.log-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 10px;
  border-top: 1px solid #eee;
  font-size: 12px;
  color: #999;
}
</style>

