/**
 * Axios 實例配置
 * 包含 Token 自動刷新機制
 */
import axios from 'axios'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'

// 創建 axios 實例
const api = axios.create({
    baseURL: '/api/v1',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    },
    withCredentials: true // 啟用 Cookie 支援（重要！）
})

// 是否正在刷新 Token
let isRefreshing = false
// 刷新 Token 期間的請求隊列
let refreshSubscribers = []

/**
 * 添加到刷新隊列
 */
function subscribeTokenRefresh(cb) {
    refreshSubscribers.push(cb)
}

/**
 * 執行刷新隊列
 */
function onRefreshed(token) {
    refreshSubscribers.forEach(cb => cb(token))
    refreshSubscribers = []
}

// ============ 請求攔截器 ============
api.interceptors.request.use(
    (config) => {
        // 自動添加 Access Token
        const accessToken = localStorage.getItem('accessToken')
        if (accessToken) {
            config.headers.Authorization = `Bearer ${accessToken}`
        }
        return config
    },
    (error) => {
        console.error('❌ 請求攔截器錯誤:', error)
        return Promise.reject(error)
    }
)

// ============ 回應攔截器 ============
api.interceptors.response.use(
    (response) => {
        console.log('📥 收到回應:', response.config.url, '狀態:', response.status)
        console.log('📦 回應資料:', response.data)
        // 直接返回 data
        return response
    },
    async (error) => {
        console.error('❌ 回應錯誤:', error.config?.url, error.response?.status)

        const originalRequest = error.config

        // Token 過期或無效，嘗試刷新
        if (error.response?.status === 401 && !originalRequest._retry) {
            console.log('🔄 Token 過期或無效，嘗試刷新...')

            if (isRefreshing) {
                console.log('⏳ 已在刷新中，加入隊列...')
                // 正在刷新，將請求加入隊列
                return new Promise((resolve) => {
                    subscribeTokenRefresh((token) => {
                        originalRequest.headers.Authorization = `Bearer ${token}`
                        resolve(api(originalRequest))
                    })
                })
            }

            originalRequest._retry = true
            isRefreshing = true

            try {
                console.log('🔄 發送刷新請求...')
                // 刷新 Token - 後端會從 Cookie 中讀取 refreshToken
                const response = await axios.post('/api/v1/auth/refresh', {}, {
                    withCredentials: true // 確保帶上 Cookie
                })

                console.log('✅ 刷新回應:', response.data)

                if (response.data.code === 200) {
                    const { accessToken: newAccessToken } = response.data.apiData

                    // 保存新 Access Token
                    localStorage.setItem('accessToken', newAccessToken)
                    console.log('✅ 已更新 Access Token')

                    // 更新請求 Header
                    originalRequest.headers.Authorization = `Bearer ${newAccessToken}`

                    // 執行刷新隊列
                    onRefreshed(newAccessToken)

                    isRefreshing = false

                    // 重試原請求
                    console.log('🔄 重試原請求...')
                    return api(originalRequest)
                } else {
                    throw new Error('Refresh token failed')
                }
            } catch (refreshError) {
                console.error('❌ Token 刷新失敗:', refreshError)
                // 刷新失敗，導向登入頁
                isRefreshing = false
                refreshSubscribers = []
                localStorage.removeItem('accessToken')
                localStorage.removeItem('user')
                console.log('🔒 Token 無效，導向登入頁')
                router.push('/login')
                return Promise.reject(refreshError)
            }
        }

        // 403 錯誤且錯誤訊息包含 JWT 相關 → 可能是簽名錯誤
        if (error.response?.status === 403) {
            const errorMsg = error.response?.data?.message || error.message || ''
            if (errorMsg.includes('JWT') || errorMsg.includes('signature')) {
                console.error('❌ JWT 簽名錯誤，清除舊 Token 並導向登入頁')
                localStorage.removeItem('accessToken')
                localStorage.removeItem('user')
                router.push('/login')
                return Promise.reject(new Error('Token 簽名驗證失敗，請重新登入'))
            }
        }

        // 其他錯誤
        return Promise.reject(error)
    }
)

export default api

