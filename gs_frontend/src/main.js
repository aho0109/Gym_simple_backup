import { createApp } from 'vue'
import { createPinia } from 'pinia'
import router from './router'
import App from './App.vue'
import './style.css'

// ===== Console 测试 =====
console.log('%c🚀 应用启动中...', 'color: blue; font-size: 16px; font-weight: bold;')
console.log('Console 对象:', console)
console.log('当前环境:', import.meta.env.MODE)
console.log('开发模式:', import.meta.env.DEV)
console.log('生产模式:', import.meta.env.PROD)

// 全局错误处理
window.addEventListener('error', (event) => {
  console.error('❌ 全局错误:', event.error)
})

window.addEventListener('unhandledrejection', (event) => {
  console.error('❌ 未处理的 Promise 拒绝:', event.reason)
})

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)

// Vue 全局错误处理
app.config.errorHandler = (err, instance, info) => {
  console.error('❌ Vue 错误:', err)
  console.error('错误信息:', info)
  console.error('组件实例:', instance)
}

app.mount('#app')

console.log('%c✅ 应用已挂载', 'color: green; font-size: 16px; font-weight: bold;')

