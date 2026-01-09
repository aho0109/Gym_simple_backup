<template>
  <div class="qr-page">
    <h1>進出場 QR Code</h1>

<!--    <div class="facility-selector">-->
<!--      <button-->
<!--        :class="{ active: selectedFacility === 'GYM' }"-->
<!--        @click="selectedFacility = 'GYM'"-->
<!--      >-->
<!--        🏋️ 健身房-->
<!--      </button>-->
<!--      <button-->
<!--        :class="{ active: selectedFacility === 'SWIM' }"-->
<!--        @click="selectedFacility = 'SWIM'"-->
<!--      >-->
<!--        🏊 游泳池-->
<!--      </button>-->
<!--    </div>-->

    <div v-if="qrData" class="qr-container">
      <div class="qr-code">
        <qrcode-vue :value="qrData.token" :size="300" level="H" />
      </div>

      <div class="countdown">
        <div class="progress-ring">
          <svg width="120" height="120">
            <circle cx="60" cy="60" r="54"
              :stroke-dasharray="circumference"
              :stroke-dashoffset="progressOffset"
              stroke-width="6"
              fill="none"
              :stroke="countdown <= 5 ? '#dc3545' : '#007bff'"
              transform="rotate(-90 60 60)"
            />
          </svg>
          <div class="countdown-text">
            <span class="seconds">{{ countdown }}</span>
            <span class="label">秒</span>
          </div>
        </div>
        <p class="hint">請於期限內完成掃碼</p>
      </div>
    </div>

    <div v-else class="qr-placeholder">
      <p>{{ errorMessage || '請點擊下方按鈕產生 QR Code' }}</p>
    </div>

    <button
      @click="generateQr"
      class="btn btn-primary btn-large"
      :disabled="loading"
    >
      {{ loading ? '產生中...' : (qrData ? '重新產生' : '產生 QR Code') }}
    </button>
  </div>
</template>

<script setup>
import { ref, computed, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import QrcodeVue from 'qrcode.vue'
import { generateQr as generateQrApi } from '@/api/qr'

const route = useRoute()
const selectedFacility = ref(route.query.facility || 'GYM')
const qrData = ref(null)
const countdown = ref(15)
const loading = ref(false)
const errorMessage = ref('')
let timer = null

// 圓形進度條計算
const circumference = 2 * Math.PI * 54
const progressOffset = computed(() => {
  const progress = countdown.value / 15
  return circumference * (1 - progress)
})

const generateQr = async () => {
  loading.value = true
  errorMessage.value = ''

  // 清除舊的定時器
  if (timer) {
    clearInterval(timer)
  }

  try {
    const response = await generateQrApi({ facility: selectedFacility.value })

    if (response.data.code === 200) {
      qrData.value = response.data.apiData
      countdown.value = 15

      // 開始倒數
      timer = setInterval(() => {
        countdown.value--

        if (countdown.value <= 0) {
          clearInterval(timer)
          qrData.value = null
          errorMessage.value = 'QR Code 已過期，請重新產生'
        }
      }, 1000)
    } else {
      errorMessage.value = response.data.message
    }
  } catch (error) {
    errorMessage.value = error.response?.data?.message || '產生失敗'
  } finally {
    loading.value = false
  }
}

// 清理定時器
onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped>
.qr-page {
  max-width: 600px;
  margin: 0 auto;
  text-align: center;
}

.facility-selector {
  display: flex;
  gap: 10px;
  justify-content: center;
  margin: 30px 0;
}

.facility-selector button {
  flex: 1;
  max-width: 200px;
  padding: 15px;
  border: 2px solid #ddd;
  background: white;
  cursor: pointer;
  border-radius: 8px;
  font-size: 16px;
  transition: all 0.3s;
}

.facility-selector button:hover {
  border-color: #007bff;
}

.facility-selector button.active {
  border-color: #007bff;
  background: #007bff;
  color: white;
}

.qr-container {
  background: white;
  border-radius: 12px;
  padding: 40px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  margin: 30px 0;
}

.qr-code {
  margin-bottom: 30px;
}

.countdown {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}

.progress-ring {
  position: relative;
  width: 120px;
  height: 120px;
}

.countdown-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
}

.seconds {
  font-size: 36px;
  font-weight: bold;
  color: #333;
}

.label {
  font-size: 14px;
  color: #666;
}

.hint {
  color: #666;
  font-size: 14px;
}

.qr-placeholder {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 80px 40px;
  margin: 30px 0;
  color: #666;
}

.btn-large {
  padding: 15px 40px;
  font-size: 18px;
}
</style>

