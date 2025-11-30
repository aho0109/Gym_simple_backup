<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-card">
        <h1 class="login-title">🏋️ 運動中心登入</h1>

        <form @submit.prevent="handleLogin" class="login-form">
          <div class="form-group">
            <label>Email</label>
            <input
                v-model="form.email"
                type="email"
                placeholder="請輸入 Email"
                required
            />
          </div>

          <div class="form-group">
            <label>密碼</label>
            <input
                v-model="form.password"
                type="password"
                placeholder="請輸入密碼"
                required
            />
          </div>

          <button type="submit" class="btn btn-primary btn-block" :disabled="loading">
            {{ loading ? '登入中...' : '登入' }}
          </button>

          <p class="error-message" v-if="errorMessage">
            {{ errorMessage }}
          </p>
        </form>

        <div class="test-buttons">
          <p class="test-label">快速測試：</p>
          <button type="button" class="btn btn-test" @click="fillAdmin">
            管理者
          </button>
          <button type="button" class="btn btn-test" @click="fillUser">
            一般人
          </button>
        </div>

        <div class="login-footer">
          <p>還沒有帳號？<RouterLink to="/register">立即註冊</RouterLink></p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const form = ref({
  email: '',
  password: ''
})

const loading = ref(false)
const errorMessage = ref('')

// 組件掛載時清除舊的 Token（避免簽名不匹配）
onMounted(() => {
  console.log('🧹 登入頁面：清除舊的認證數據')
  localStorage.removeItem('accessToken')
  localStorage.removeItem('user')
  // 不清除整個 localStorage，以免影響其他數據
})

const handleLogin = async () => {
  loading.value = true
  errorMessage.value = ''

  try {
    const result = await authStore.login(form.value)

    if (result.success) {
      router.push('/')
    } else {
      errorMessage.value = result.message
    }
  } catch (error) {
    errorMessage.value = '登入失敗，請稍後再試'
  } finally {
    loading.value = false
  }
}

const fillAdmin = () => {
  form.value.email = 'admin@example.com'
  form.value.password = 'password123'
}

const fillUser = () => {
  form.value.email = 'user@example.com'
  form.value.password = 'password123'
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-container {
  width: 100%;
  max-width: 400px;
  padding: 20px;
}

.login-card {
  background: white;
  border-radius: 12px;
  padding: 40px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.2);
}

.login-title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-size: 24px;
}

.login-form {
  margin-bottom: 20px;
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

.test-buttons {
  text-align: center;
  padding: 20px 0;
  border-top: 1px solid #eee;
  border-bottom: 1px solid #eee;
  margin-bottom: 20px;
}

.test-label {
  color: #666;
  font-size: 14px;
  margin-bottom: 10px;
}

.btn-test {
  background: #6c757d;
  color: white;
  border: none;
  padding: 8px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  margin: 0 5px;
  transition: background 0.3s;
}

.btn-test:hover {
  background: #5a6268;
}

.login-footer {
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.login-footer p {
  color: #666;
  font-size: 14px;
}

.login-footer a {
  color: #007bff;
  text-decoration: none;
}

.login-footer a:hover {
  text-decoration: underline;
}
</style>

