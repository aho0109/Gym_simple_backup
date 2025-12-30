<template>
  <div class="profile-page">
    <h1>個人資料</h1>

    <div v-if="loading" class="loading">載入中...</div>

    <div v-else-if="user" class="profile-card">
      <div class="profile-item">
        <span class="label">姓名</span>
        <span class="value">{{ user.name }}</span>
      </div>
      <div class="profile-item">
        <span class="label">Email</span>
        <span class="value">{{ user.email }}</span>
      </div>
      <div class="profile-item">
        <span class="label">手機</span>
        <span class="value">{{ user.phone }}</span>
      </div>
      <div class="profile-item">
        <span class="label">角色</span>
        <span class="value">{{ user.role === 'ROLE_ADMIN' ? '管理員' : '一般會員' }}</span>
      </div>
      <div class="profile-item">
        <span class="label">註冊時間</span>
        <span class="value">{{ formatTime(user.createdTime) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getProfile } from '@/api/auth'

const user = ref(null)
const loading = ref(true)

const loadProfile = async () => {
  console.log('=== 開始載入個人資料 ===')
  loading.value = true
  try {
    const response = await getProfile()
    console.log('個人資料回應:', response)
    console.log('回應資料:', response.data)

    if (response.data.code === 200) {
      user.value = response.data.apiData // TODO: 確認資料結構，為何套兩層
      console.log('✅ 個人資料載入成功:', user.value)
    } else {
      console.error('❌ 個人資料載入失敗:', response.data.message)
    }
  } catch (error) {
    console.error('❌ 載入個人資料異常:', error)
    console.error('錯誤詳情:', error.response)
  } finally {
    loading.value = false
    console.log('=== 個人資料載入完成 ===')
    console.log('user.value:', user.value)
    console.log('loading.value:', loading.value)
  }
}

const formatTime = (time) => {
  return new Date(time).toLocaleDateString('zh-TW')
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.profile-page {
  max-width: 600px;
  margin: 0 auto;
}

.profile-card {
  background: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.profile-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid #eee;
}

.profile-item:last-child {
  border-bottom: none;
}

.label {
  color: #666;
  font-weight: 500;
}

.value {
  color: #333;
}
</style>

