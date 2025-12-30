<template>
  <div v-if="show" class="modal-overlay" @click.self="close">
    <div class="modal-content">
      <div class="modal-header">
        <h2>購買確認</h2>
        <button class="close-btn" @click="close">&times;</button>
      </div>

      <div class="modal-body">
        <!-- 方案資訊 -->
        <div class="plan-summary">
          <h3>{{ plan.title }}</h3>
          <div class="summary-item">
            <span>場域</span>
            <span>{{ getFacilityName(plan.facility) }}</span>
          </div>
          <div class="summary-item">
            <span>有效期</span>
            <span>{{ plan.period }} 天</span>
          </div>
          <div class="summary-item">
            <span>原價</span>
            <span class="price">NT$ {{ plan.price }}</span>
          </div>
        </div>

        <!-- 點數折抵 -->
        <div class="point-section">
          <div class="point-header">
            <label>
              <input type="checkbox" v-model="usePoints" @change="handlePointsToggle" />
              使用點數折抵
            </label>
            <span class="available-points">可用點數：{{ availablePoints }}</span>
          </div>

          <div v-if="usePoints" class="point-input">
            <label>折抵點數（1點 = 1元）</label>
            <input
                type="number"
                v-model.number="pointsToRedeem"
                :max="maxRedeemablePoints"
                min="0"
                @input="validatePoints"
                placeholder="請輸入折抵點數"
            />
            <p class="hint">最多可折抵 {{ maxRedeemablePoints }} 點</p>
          </div>
        </div>

        <!-- 價格計算 -->
        <div class="price-summary">
          <div class="summary-row">
            <span>原價</span>
            <span>NT$ {{ plan.price }}</span>
          </div>
          <div v-if="pointsToRedeem > 0" class="summary-row discount">
            <span>點數折抵</span>
            <span>- NT$ {{ pointsToRedeem }}</span>
          </div>
          <div class="summary-row total">
            <span>實付金額</span>
            <span class="amount">NT$ {{ finalAmount }}</span>
          </div>
          <div class="summary-row reward">
            <span>購買回饋</span>
            <span class="reward-points">+{{ pointReward }} 點</span>
          </div>
        </div>
      </div>

      <div class="modal-footer">
        <button class="btn btn-secondary" @click="close">取消</button>
        <button class="btn btn-primary" @click="handleConfirm" :disabled="processing">
          {{ processing ? '處理中...' : '確認購買' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { getMyPointAccount } from '@/api/point'

const props = defineProps({
  show: Boolean,
  plan: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['close', 'confirm'])

const usePoints = ref(false)
const pointsToRedeem = ref(0)
const processing = ref(false)
const pointBalance = ref(0)
const loadingPoints = ref(false)

// 可用點數（從後端獲取）
const availablePoints = computed(() => {
  return Math.floor(pointBalance.value)
})

// 最多可折抵點數（不能超過原價和可用點數）
const maxRedeemablePoints = computed(() => {
  return Math.min(props.plan.price, availablePoints.value)
})

// 實付金額
const finalAmount = computed(() => {
  return Math.max(0, props.plan.price - pointsToRedeem.value)
})

// 購買回饋點數（從 plan 中計算）
const pointReward = computed(() => {
  // 如果 plan 有 rewardRateValue，使用它；否則預設 0.2
  const rate = props.plan.rewardRateValue || 0.2
  return (props.plan.price * rate).toFixed(1)
})

// 獲取場域中文名稱
const getFacilityName = (facility) => {
  const facilityMap = {
    'GYM': '🏋️ 健身房',
    'SWIM': '🏊 游泳池'
  }
  return facilityMap[facility] || facility
}

// 載入點數帳戶
const loadPointAccount = async () => {
  loadingPoints.value = true
  try {
    const response = await getMyPointAccount()
    if (response.data.code === 200) {
      pointBalance.value = response.data.apiData.balance || 0
      console.log('✅ 點數帳戶載入成功，餘額:', pointBalance.value)
    }
  } catch (error) {
    console.error('❌ 載入點數帳戶失敗:', error)
    pointBalance.value = 0
  } finally {
    loadingPoints.value = false
  }
}

// 處理點數開關
const handlePointsToggle = () => {
  if (!usePoints.value) {
    pointsToRedeem.value = 0
  }
}

// 驗證點數輸入
const validatePoints = () => {
  if (pointsToRedeem.value < 0) {
    pointsToRedeem.value = 0
  }
  if (pointsToRedeem.value > maxRedeemablePoints.value) {
    pointsToRedeem.value = maxRedeemablePoints.value
  }
}

// 確認購買
const handleConfirm = () => {
  emit('confirm', {
    ticketPlanId: props.plan.id,
    pointRedeemed: usePoints.value ? pointsToRedeem.value : 0
  })
}

// 關閉對話框
const close = () => {
  emit('close')
}

// 重置狀態
watch(() => props.show, (newVal) => {
  if (newVal) {
    usePoints.value = false
    pointsToRedeem.value = 0
    processing.value = false
    loadPointAccount() // 每次打開對話框時重新載入點數
  }
})

// 組件掛載時載入點數
onMounted(() => {
  if (props.show) {
    loadPointAccount()
  }
})
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.modal-header h2 {
  margin: 0;
  font-size: 20px;
}

.close-btn {
  background: none;
  border: none;
  font-size: 28px;
  cursor: pointer;
  color: #999;
  line-height: 1;
  padding: 0;
  width: 30px;
  height: 30px;
}

.close-btn:hover {
  color: #333;
}

.modal-body {
  padding: 20px;
}

.plan-summary {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.plan-summary h3 {
  margin: 0 0 15px 0;
  font-size: 18px;
  color: #333;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #e9ecef;
}

.summary-item:last-child {
  border-bottom: none;
}

.summary-item .price {
  color: #007bff;
  font-weight: bold;
}

.point-section {
  margin-bottom: 20px;
  padding: 15px;
  background: #fff9e6;
  border-radius: 8px;
}

.point-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.point-header label {
  cursor: pointer;
  font-weight: 500;
}

.available-points {
  color: #ff9800;
  font-size: 14px;
}

.point-input {
  margin-top: 15px;
}

.point-input label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #666;
}

.point-input input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
}

.point-input .hint {
  margin-top: 5px;
  font-size: 12px;
  color: #999;
}

.price-summary {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 8px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
}

.summary-row.discount {
  color: #28a745;
}

.summary-row.total {
  border-top: 2px solid #dee2e6;
  margin-top: 10px;
  padding-top: 10px;
  font-weight: bold;
  font-size: 18px;
}

.summary-row.total .amount {
  color: #007bff;
}

.summary-row.reward {
  color: #ff9800;
  font-size: 14px;
}

.reward-points {
  font-weight: bold;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 20px;
  border-top: 1px solid #eee;
}

.btn {
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  border: none;
  transition: all 0.3s;
}

.btn-secondary {
  background: #6c757d;
  color: white;
}

.btn-secondary:hover {
  background: #5a6268;
}

.btn-primary {
  background: #007bff;
  color: white;
}

.btn-primary:hover {
  background: #0056b3;
}

.btn-primary:disabled {
  background: #ccc;
  cursor: not-allowed;
}
</style>

