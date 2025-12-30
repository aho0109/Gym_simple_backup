<template>
  <div class="entry-logs-page">
    <h1>進場記錄</h1>

    <div class="filter-tabs">
      <button :class="{ active: facilityFilter === null }" @click="facilityFilter = null">
        全部
      </button>
      <button :class="{ active: facilityFilter === 'GYM' }" @click="facilityFilter = 'GYM'">
        🏋️ 健身房
      </button>
      <button :class="{ active: facilityFilter === 'SWIM' }" @click="facilityFilter = 'SWIM'">
        🏊 游泳池
      </button>
    </div>

    <div v-if="loading" class="loading">載入中...</div>

    <div v-else-if="filteredLogs.length === 0" class="empty-state">
      <p>尚無進場記錄</p>
    </div>

    <div v-else class="log-list">
      <div v-for="log in filteredLogs" :key="log.id" class="log-card">
        <div class="log-header">
          <span class="facility">{{ getFacilityIcon(log.facility) }} {{ getFacilityName(log.facility) }}</span>
          <span :class="['status-badge', getStatusClass(log)]">
            {{ getStatusText(log) }}
          </span>
        </div>

        <div class="log-body">
          <div class="info-row">
            <span class="label">會員</span>
            <span class="value">{{ log.memberName || '-' }}</span>
          </div>
          <div class="info-row">
            <span class="label">進場時間</span>
            <span class="value">{{ formatTime(log.entryTime) }}</span>
          </div>
          <div class="info-row" v-if="log.exitTime">
            <span class="label">離場時間</span>
            <span class="value">{{ formatTime(log.exitTime) }}</span>
          </div>
          <div class="info-row" v-if="log.minutes">
            <span class="label">使用時長</span>
            <span class="value">{{ formatDuration(log.minutes) }}</span>
          </div>
          <div class="info-row points" v-if="log.pointReward && log.pointReward > 0">
            <span class="label">獲得點數</span>
            <span class="value">+{{ log.pointReward }} 點</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getMyEntryLogs } from '@/api/entry'

const logs = ref([])
const facilityFilter = ref(null)
const loading = ref(true)

const filteredLogs = computed(() => {
  if (!facilityFilter.value) {
    return logs.value
  }
  return logs.value.filter(log => log.facility === facilityFilter.value)
})

const loadLogs = async () => {
  loading.value = true
  try {
    const response = await getMyEntryLogs({ page: 0, size: 50 })
    if (response.data.code === 200) {
      logs.value = response.data.apiData.content
    }
  } catch (error) {
    console.error('載入進場記錄失敗', error)
  } finally {
    loading.value = false
  }
}

const getFacilityIcon = (facility) => {
  return facility === 'GYM' ? '🏋️' : '🏊'
}

const getFacilityName = (facility) => {
  const facilityMap = {
    'GYM': '健身房',
    'SWIM': '游泳池'
  }
  return facilityMap[facility] || facility
}

const getStatusClass = (log) => {
  // 有離場時間就是已完成，否則進行中
  return log.exitTime ? 'status-completed' : 'status-active'
}

const getStatusText = (log) => {
  return log.exitTime ? '已完成' : '進行中'
}

const formatTime = (time) => {
  return new Date(time).toLocaleString('zh-TW', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const formatDuration = (minutes) => {
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return hours > 0 ? `${hours} 小時 ${mins} 分鐘` : `${mins} 分鐘`
}

onMounted(() => {
  loadLogs()
})
</script>

<style scoped>
.entry-logs-page {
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

.log-list {
  display: grid;
  gap: 15px;
}

.log-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.log-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.facility {
  font-size: 16px;
  font-weight: bold;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-completed {
  background: #d4edda;
  color: #155724;
}

.status-active {
  background: #fff3cd;
  color: #856404;
}

.status-in_progress {
  background: #fff3cd;
  color: #856404;
}

.log-body {
  display: grid;
  gap: 10px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-row.points {
  padding-top: 10px;
  border-top: 1px solid #eee;
  margin-top: 5px;
}

.info-row.points .value {
  color: #28a745;
  font-weight: bold;
  font-size: 16px;
}

.label {
  color: #666;
  font-size: 14px;
}

.value {
  font-weight: 500;
}
</style>

