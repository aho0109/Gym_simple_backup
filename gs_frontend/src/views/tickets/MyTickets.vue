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
          <span class="facility">{{ getFacilityIcon(ticket.facility) }} {{ ticket.planTitle }}</span>
          <span :class="['status-badge', `status-${ticket.status.toLowerCase()}`]">
            {{ getStatusLabel(ticket.status) }}
          </span>
        </div>

        <div class="ticket-body">
          <div class="info-row">
            <span class="label">票券編號</span>
            <span class="value">{{ ticket.id }}</span>
          </div>
          <div class="info-row">
            <span class="label">有效期</span>
            <span class="value">{{ ticket.startDate }} 到 {{ ticket.expireDate }}</span>
          </div>
          <div class="info-row">
            <span class="label">剩餘天數</span>
            <span
                class="value"
                :class="{ warning: (Math.ceil((new Date(ticket.expireDate) - new Date()) / (1000 * 60 * 60 * 24)) <= 7) }"
            >
                {{ Math.max(0, Math.ceil((new Date(ticket.expireDate) - new Date()) / (1000 * 60 * 60 * 24))) }} 天
            </span>
          </div>
        </div>

<!--        <div class="ticket-footer" v-if="ticket.status === 'ACTIVE'">-->
<!--          <button @click="handlePause(ticket)" class="btn btn-secondary">暫停</button>-->
<!--          <RouterLink :to="{ name: 'QrCode', query: { facility: ticket.facility } }" class="btn btn-primary">-->
<!--            立即使用-->
<!--          </RouterLink>-->
<!--        </div>-->
<!--        <div class="ticket-footer" v-else-if="ticket.status === 'INACTIVE'">-->
<!--          <button @click="handleResume(ticket)" class="btn btn-primary">恢復</button>-->
<!--        </div>-->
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
  text-decoration: none;
  text-align: center;
}
</style>

