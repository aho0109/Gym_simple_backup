<template>
  <div class="dashboard">
    <h1>管理者儀表板</h1>

    <div class="stats-grid">
      <div class="stat-card">
        <h3>👥 會員總數</h3>
        <p class="stat-value">-</p>
      </div>
      <div class="stat-card">
        <h3>🎫 票券方案</h3>
        <p class="stat-value">-</p>
      </div>
      <div class="stat-card">
        <h3>💰 本月營收</h3>
        <p class="stat-value">-</p>
      </div>
      <div class="stat-card">
        <h3>📊 本月進場</h3>
        <p class="stat-value">-</p>
      </div>
    </div>

    <p class="hint">管理功能開發中...</p>
  </div>
</template>

<script setup>
</script>

<style scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin: 30px 0;
}

.stat-card {
  background: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  text-align: center;
}

.stat-card h3 {
  font-size: 16px;
  color: #666;
  margin-bottom: 15px;
}

.stat-value {
  font-size: 36px;
  font-weight: bold;
  color: #007bff;
}

.hint {
  text-align: center;
  color: #999;
  margin-top: 40px;
}
</style>

