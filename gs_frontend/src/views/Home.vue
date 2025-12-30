<template>
  <div class="home">
    <div class="hero">
      <h1>歡迎來到51區運動中心</h1>
      <p>提供設施：健身房 · 游泳池</p>
      <RouterLink to="/plans" class="btn btn-primary btn-large">
        立即購買票券
      </RouterLink>
    </div>

    <div class="features">
      <div class="feature-card">
        <h3>🎫 多種方案</h3>
        <p>月票、季票、特殊檔期票</p>
      </div>
      <div class="feature-card">
        <h3>💰 點數回饋</h3>
        <p>運動賺取點數，提升國民運動意識</p>
      </div>
      <div class="feature-card">
        <h3>📱 QR Code 進場</h3>
        <p>所有場域通用，便捷進出場</p>
      </div>
    </div>
  </div>
</template>

<script setup>
</script>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto;
}

.hero {
  text-align: center;
  padding: 80px 20px;
}

.hero h1 {
  font-size: 48px;
  margin-bottom: 20px;
  color: #333;
}

.hero p {
  font-size: 20px;
  color: #666;
  margin-bottom: 40px;
}

.btn-large {
  padding: 15px 40px;
  font-size: 18px;
  text-decoration: none;
}

.features {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 30px;
  padding: 40px 20px;
}

.feature-card {
  background: white;
  padding: 40px;
  border-radius: 12px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.feature-card h3 {
  font-size: 24px;
  margin-bottom: 15px;
}

.feature-card p {
  color: #666;
}
</style>

