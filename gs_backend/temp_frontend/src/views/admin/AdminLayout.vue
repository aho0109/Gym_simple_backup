<template>
  <div class="admin-layout">
    <div class="admin-sidebar">
      <h2>⚙️ 管理後台</h2>
      <nav class="admin-nav">
        <RouterLink to="/admin/dashboard" class="nav-item">
          📊 儀表板
        </RouterLink>
        <RouterLink to="/admin/plans" class="nav-item">
          🎫 票券方案
        </RouterLink>
        <RouterLink to="/admin/reward-rates" class="nav-item">
          💰 回饋比率
        </RouterLink>
        <RouterLink to="/admin/members" class="nav-item">
          👥 會員管理
        </RouterLink>
        <RouterLink to="/" class="nav-item back">
          ← 返回首頁
        </RouterLink>
      </nav>
    </div>

    <div class="admin-content">
      <RouterView />
    </div>
  </div>
</template>

<script setup>
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: calc(100vh - 60px);
  gap: 20px;
}

.admin-sidebar {
  width: 250px;
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  height: fit-content;
  position: sticky;
  top: 80px;
}

.admin-sidebar h2 {
  margin-bottom: 20px;
  color: #dc3545;
}

.admin-nav {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.nav-item {
  padding: 12px 16px;
  text-decoration: none;
  color: #666;
  border-radius: 4px;
  transition: all 0.3s;
}

.nav-item:hover {
  background: #f8f9fa;
  color: #007bff;
}

.nav-item.router-link-active {
  background: #007bff;
  color: white;
}

.nav-item.back {
  margin-top: 20px;
  border-top: 1px solid #eee;
  padding-top: 20px;
}

.admin-content {
  flex: 1;
  min-width: 0;
}
</style>

