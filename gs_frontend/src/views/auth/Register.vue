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

