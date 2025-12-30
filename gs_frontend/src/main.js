import { createApp } from 'vue'
import { createPinia } from 'pinia'
import router from './router'
import App from './App.vue'
import './style.css'

// ===== Console 测试 =====
console.log('啟動中...', 'color: blue; font-size: 16px; font-weight: bold;')
console.log('Console 輸出:', console)
console.log('當前環境:', import.meta.env.MODE)
console.log('開發模式:', import.meta.env.DEV)
console.log('生產模式:', import.meta.env.PROD)

// 全局錯誤處理
window.addEventListener('error', (event) => {
  console.error('❌ 全局錯誤:', event.error)
})

window.addEventListener('unhandledrejection', (event) => {
  console.error('❌ 未處理的 Promise 拒絕:', event.reason)
})

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)

// Vue 全局錯誤處理
app.config.errorHandler = (err, instance, info) => {
  console.error('❌ Vue 錯誤:', err)
  console.error('錯誤訊息:', info)
  console.error('組件實例:', instance)
}

app.mount('#app')

console.log('應用已掛載', 'color: green; font-size: 16px; font-weight: bold;')

