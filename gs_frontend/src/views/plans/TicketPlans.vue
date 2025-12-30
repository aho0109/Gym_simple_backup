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
        <div class="facility-badge">{{ plan.facilityName }}</div>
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getAllPlans } from '@/api/ticketPlan'

const router = useRouter()
const authStore = useAuthStore()
const plans = ref([])
const filter = ref('ALL')
const loading = ref(true)

const filteredPlans00 = computed(() => {
  if (filter.value === 'ALL') {
    return plans.value
  }
  return plans.value.filter(plan => {
    return plan.facility.includes(filter.value === 'GYM' ? '健身房' : '游泳池')
  })
})

// 修改：安全檢查 facilityName，避免 includes 在 undefined 上拋錯
const filteredPlans01 = computed(() => {
  if (filter.value === 'ALL') {
    console.log("測試")
    console.log(plans.value)
    console.log(filter.value)
    return plans.value
  }
  const target = filter.value === 'GYM' ? 'GYM' : 'SWIM'
  return plans.value.filter(plan => {
    const name = plan && plan.facility != null ? String(plan.facility) : ''
    return name.includes(target)
  })
})

const filteredPlans = computed(() => {
  if (filter.value === 'ALL') return plans.value
  return plans.value.filter(plan => plan && plan.facility === filter.value)
})

const loadPlans = async () => {
  loading.value = true
  try {
    const response = await getAllPlans()
    if (response.data.code === 200) {
      plans.value = response.data.apiData
    }
  } catch (error) {
    console.error('載入方案失敗', error)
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
  alert('購買功能開發中...')
}

onMounted(() => {
  loadPlans()
})
</script>

<style scoped>
.plans-page {
  max-width: 1200px;
  margin: 0 auto;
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
}
</style>

