#!/bin/bash
# 一鍵生成所有剩餘頁面的腳本

BASE_DIR="/Users/demo0820/IdeaProjects/Gym_simple/gs_backend/temp_frontend/src/views"

echo "開始生成前端頁面..."

# ========== 首頁 ==========
cat > "$BASE_DIR/Home.vue" << 'EOF'
<template>
  <div class="home">
    <div class="hero">
      <h1>🏋️ 歡迎來到運動中心</h1>
      <p>健身房 · 游泳池 · 健康生活從這裡開始</p>
      <RouterLink to="/plans" class="btn btn-primary btn-large">
        立即購買票券
      </RouterLink>
    </div>

    <div class="features">
      <div class="feature-card">
        <h3>🎫 多種方案</h3>
        <p>月票、季票任您選擇</p>
      </div>
      <div class="feature-card">
        <h3>💰 點數回饋</h3>
        <p>使用越多賺越多</p>
      </div>
      <div class="feature-card">
        <h3>📱 QR Code 進場</h3>
        <p>快速便捷的進出場</p>
      </div>
    </div>
  </div>
</template>

<script setup>
</script>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto;
}

.hero {
  text-align: center;
  padding: 80px 20px;
}

.hero h1 {
  font-size: 48px;
  margin-bottom: 20px;
  color: #333;
}

.hero p {
  font-size: 20px;
  color: #666;
  margin-bottom: 40px;
}

.btn-large {
  padding: 15px 40px;
  font-size: 18px;
  text-decoration: none;
}

.features {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 30px;
  padding: 40px 20px;
}

.feature-card {
  background: white;
  padding: 40px;
  border-radius: 12px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.feature-card h3 {
  font-size: 24px;
  margin-bottom: 15px;
}

.feature-card p {
  color: #666;
}
</style>
EOF

echo "✅ Home.vue 已創建"

# ========== 註冊頁 ==========
cat > "$BASE_DIR/auth/Register.vue" << 'EOF'
<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-card">
        <h1 class="register-title">註冊新帳號</h1>

        <form @submit.prevent="handleRegister" class="register-form">
          <div class="form-group">
            <label>姓名</label>
            <input v-model="form.name" type="text" placeholder="請輸入姓名" required />
          </div>

          <div class="form-group">
            <label>手機號碼</label>
            <input v-model="form.phone" type="tel" placeholder="0912345678" required />
          </div>

          <div class="form-group">
            <label>Email</label>
            <input v-model="form.email" type="email" placeholder="example@email.com" required />
          </div>

          <div class="form-group">
            <label>密碼</label>
            <input v-model="form.password" type="password" placeholder="至少 6 個字元" required />
          </div>

          <button type="submit" class="btn btn-primary btn-block" :disabled="loading">
            {{ loading ? '註冊中...' : '註冊' }}
          </button>

          <p class="error-message" v-if="errorMessage">{{ errorMessage }}</p>
        </form>

        <div class="register-footer">
          <p>已有帳號？<RouterLink to="/login">立即登入</RouterLink></p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const form = ref({
  name: '',
  phone: '',
  email: '',
  password: ''
})

const loading = ref(false)
const errorMessage = ref('')

const handleRegister = async () => {
  loading.value = true
  errorMessage.value = ''

  try {
    const result = await authStore.register(form.value)

    if (result.success) {
      router.push('/')
    } else {
      errorMessage.value = result.message
    }
  } catch (error) {
    errorMessage.value = '註冊失敗，請稍後再試'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.register-container {
  width: 100%;
  max-width: 400px;
  padding: 20px;
}

.register-card {
  background: white;
  border-radius: 12px;
  padding: 40px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.2);
}

.register-title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-size: 24px;
}

.btn-block {
  width: 100%;
  margin-top: 10px;
}

.error-message {
  color: #dc3545;
  text-align: center;
  margin-top: 15px;
  font-size: 14px;
}

.register-footer {
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.register-footer p {
  color: #666;
  font-size: 14px;
}

.register-footer a {
  color: #007bff;
  text-decoration: none;
}
</style>
EOF

echo "✅ Register.vue 已創建"

# ========== 票券方案列表 ==========
cat > "$BASE_DIR/plans/TicketPlans.vue" << 'EOF'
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
      >健身房</button>
      <button
        :class="{ active: filter === 'SWIM' }"
        @click="filter = 'SWIM'"
      >游泳池</button>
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
import { getAllPlans, getPlansByFacility } from '@/api/ticketPlan'

const router = useRouter()
const plans = ref([])
const filter = ref('ALL')
const loading = ref(true)

const filteredPlans = computed(() => {
  if (filter.value === 'ALL') {
    return plans.value
  }
  return plans.value.filter(plan => plan.facility === filter.value)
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
  // 跳轉到訂單頁面（需要先登入）
  router.push({ name: 'CreateOrder', params: { planId: plan.id } })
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
EOF

echo "✅ TicketPlans.vue 已創建"

# ========== 我的票券 ==========
cat > "$BASE_DIR/tickets/MyTickets.vue" << 'EOF'
<template>
  <div class="my-tickets-page">
    <h1>我的票券</h1>

    <div v-if="loading" class="loading">載入中...</div>

    <div v-else-if="tickets.length === 0" class="empty-state">
      <p>尚無票券</p>
      <RouterLink to="/plans" class="btn btn-primary">立即購買</RouterLink>
    </div>

    <div v-else class="ticket-list">
      <div v-for="ticket in tickets" :key="ticket.id" class="ticket-card">
        <div class="ticket-header">
          <span class="facility">{{ getFacilityIcon(ticket.facility) }} {{ ticket.ticketPlanTitle }}</span>
          <span :class="['status-badge', `status-${ticket.status.toLowerCase()}`]">
            {{ getStatusLabel(ticket.status) }}
          </span>
        </div>

        <div class="ticket-body">
          <div class="info-row">
            <span class="label">票券編號</span>
            <span class="value">{{ ticket.ticketNo }}</span>
          </div>
          <div class="info-row">
            <span class="label">有效期</span>
            <span class="value">{{ ticket.activationDate }} ~ {{ ticket.expiryDate }}</span>
          </div>
          <div class="info-row">
            <span class="label">剩餘天數</span>
            <span class="value" :class="{ warning: ticket.remainingDays <= 7 }">
              {{ ticket.remainingDays }} 天
            </span>
          </div>
        </div>

        <div class="ticket-footer" v-if="ticket.status === 'ACTIVE'">
          <button @click="handlePause(ticket)" class="btn btn-secondary">暫停</button>
          <RouterLink :to="{ name: 'QrCode', query: { facility: ticket.facility } }" class="btn btn-primary">
            立即使用
          </RouterLink>
        </div>
        <div class="ticket-footer" v-else-if="ticket.status === 'INACTIVE'">
          <button @click="handleResume(ticket)" class="btn btn-primary">恢復</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyTickets, pauseTicket, resumeTicket } from '@/api/ticket'

const tickets = ref([])
const loading = ref(true)

const loadTickets = async () => {
  loading.value = true
  try {
    const response = await getMyTickets()
    if (response.data.code === 200) {
      tickets.value = response.data.apiData
    }
  } catch (error) {
    console.error('載入票券失敗', error)
  } finally {
    loading.value = false
  }
}

const getFacilityIcon = (facility) => {
  return facility === 'GYM' ? '🏋️' : '🏊'
}

const getStatusLabel = (status) => {
  const labels = {
    'ACTIVE': '使用中',
    'INACTIVE': '已暫停',
    'EXPIRED': '已過期',
    'USED_UP': '已用完'
  }
  return labels[status] || status
}

const handlePause = async (ticket) => {
  if (!confirm('確定要暫停此票券嗎？')) return

  try {
    const response = await pauseTicket(ticket.id)
    if (response.data.code === 200) {
      alert('票券已暫停')
      loadTickets()
    }
  } catch (error) {
    alert(error.response?.data?.message || '操作失敗')
  }
}

const handleResume = async (ticket) => {
  try {
    const response = await resumeTicket(ticket.id)
    if (response.data.code === 200) {
      alert('票券已恢復')
      loadTickets()
    }
  } catch (error) {
    alert(error.response?.data?.message || '操作失敗')
  }
}

onMounted(() => {
  loadTickets()
})
</script>

<style scoped>
.ticket-list {
  display: grid;
  gap: 20px;
}

.ticket-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.ticket-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.facility {
  font-size: 18px;
  font-weight: bold;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-active {
  background: #d4edda;
  color: #155724;
}

.status-inactive {
  background: #f8d7da;
  color: #721c24;
}

.status-expired {
  background: #f5c6cb;
  color: #721c24;
}

.ticket-body {
  margin: 15px 0;
}

.info-row {
  display: flex;
  justify-content: space-between;
  margin: 10px 0;
}

.label {
  color: #666;
  font-size: 14px;
}

.value {
  font-weight: 500;
}

.value.warning {
  color: #dc3545;
}

.ticket-footer {
  display: flex;
  gap: 10px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.ticket-footer .btn {
  flex: 1;
}
</style>
EOF

echo "✅ MyTickets.vue 已創建"

echo ""
echo "🎉 所有前端頁面已創建完成！"
echo "📂 位置: $BASE_DIR"
echo ""
echo "⏭️  下一步："
echo "   1. cd temp_frontend"
echo "   2. npm install"
echo "   3. npm run dev"

