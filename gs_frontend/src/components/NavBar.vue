<template>
  <nav class="navbar">
    <div class="navbar-container">
      <RouterLink to="/" class="navbar-brand">
        🏋️ 運動中心
      </RouterLink>

      <div class="navbar-menu">
        <RouterLink to="/home" class="nav-link">首頁</RouterLink>
        <RouterLink to="/plans" class="nav-link">購買票券</RouterLink>

        <template v-if="authStore.isLoggedIn">
          <RouterLink to="/my-tickets" class="nav-link">我的票券</RouterLink>
          <RouterLink to="/my-orders" class="nav-link">訂單紀錄</RouterLink>
          <RouterLink to="/qr-code" class="nav-link">進場 QR</RouterLink>
          <RouterLink to="/points" class="nav-link">我的點數</RouterLink>
          <RouterLink to="/entry-logs" class="nav-link">使用記錄</RouterLink>
          <RouterLink to="/profile" class="nav-link">個人資料</RouterLink>

          <template v-if="authStore.isAdmin">
            <RouterLink to="/admin/dashboard" class="nav-link admin-link">
              ⚙️ 管理後台
            </RouterLink>
          </template>

          <div class="nav-user">
            <span class="user-name">{{ authStore.user?.name }}</span>
            <button @click="handleLogout" class="btn-logout">登出</button>
          </div>
        </template>

        <template v-else>
          <RouterLink to="/login" class="nav-link">登入</RouterLink>
          <RouterLink to="/register" class="nav-link nav-link-primary">註冊</RouterLink>
        </template>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

const handleLogout = () => {
  if (confirm('確定要登出嗎？')) {
    authStore.logout()
  }
}
</script>

<style scoped>
.navbar {
  background: white;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.navbar-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
}

.navbar-brand {
  font-size: 20px;
  font-weight: bold;
  text-decoration: none;
  color: #333;
}

.navbar-menu {
  display: flex;
  align-items: center;
  gap: 20px;
}

.nav-link {
  text-decoration: none;
  color: #666;
  font-size: 14px;
  transition: color 0.3s;
}

.nav-link:hover {
  color: #007bff;
}

.nav-link.router-link-active {
  color: #007bff;
  font-weight: 500;
}

.nav-link-primary {
  background: #007bff;
  color: white !important;
  padding: 8px 16px;
  border-radius: 4px;
}

.nav-link-primary:hover {
  background: #0056b3;
}

.admin-link {
  color: #dc3545 !important;
}

.nav-user {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-left: 20px;
  padding-left: 20px;
  border-left: 1px solid #eee;
}

.user-name {
  font-size: 14px;
  color: #333;
}

.btn-logout {
  padding: 6px 12px;
  border: 1px solid #ddd;
  background: white;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  color: #666;
  transition: all 0.3s;
}

.btn-logout:hover {
  background: #f5f5f5;
  border-color: #ccc;
}
</style>

