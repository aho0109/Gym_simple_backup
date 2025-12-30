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
            // 重要：去除可能的空白字符
            const cleanToken = accessToken.trim()
            config.headers.Authorization = `Bearer ${cleanToken}`
            console.log('📤 請求:', config.url)
            console.log('🔑 Token 長度:', cleanToken.length)
            console.log('🔑 Token 前20字元:', cleanToken.substring(0, 20) + '...')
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

        // 只在 401 時嘗試刷新 Token
        // 其他錯誤（403、500 等）直接返回
        if (error.response?.status === 401 && !originalRequest._retry) {
            console.log('========================================')
            console.log('🔄 Token 過期或無效，嘗試刷新...')
            console.log('原始請求:', originalRequest.url)
            console.log('========================================')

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
                console.log('🔄 發送刷新請求到 /api/v1/auth/refresh...')
                // 刷新 Token - 後端會從 Cookie 中讀取 refreshToken
                const response = await axios.post('/api/v1/auth/refresh', {}, {
                    withCredentials: true // 確保帶上 Cookie
                })

                console.log('✅ 刷新成功！')
                console.log('✅ 刷新回應:', response)
                console.log('✅ 刷新回應 data:', response.data)

                // 檢查回應格式：可能是 { code, apiData } 或直接是 { accessToken }
                let newAccessToken = null

                if (response.data.code === 200 && response.data.apiData) {
                    // 格式: { code: 200, apiData: { accessToken, ... } }
                    newAccessToken = response.data.apiData.accessToken
                } else if (response.data.accessToken) {
                    // 格式: { accessToken, ... }
                    newAccessToken = response.data.accessToken
                }

                if (newAccessToken) {
                    // 保存新 Access Token
                    localStorage.setItem('accessToken', newAccessToken)
                    console.log('✅ 已更新 Access Token:', newAccessToken.substring(0, 20) + '...')

                    // 更新請求 Header
                    originalRequest.headers.Authorization = `Bearer ${newAccessToken}`

                    // 執行刷新隊列
                    onRefreshed(newAccessToken)
                    console.log('✅ 已執行刷新隊列，共', refreshSubscribers.length, '個請求')

                    isRefreshing = false

                    // 重試原請求
                    console.log('🔄 重試原請求:', originalRequest.url)
                    console.log('========================================')
                    return api(originalRequest)
                } else {
                    console.error('❌ 無法從刷新回應中獲取 accessToken')
                    throw new Error('Invalid refresh response format')
                }
            } catch (refreshError) {
                console.error('========================================')
                console.error('❌ Token 刷新失敗:', refreshError)
                console.error('❌ 錯誤詳情:', refreshError.response?.data)
                console.error('========================================')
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
        // （現在不應該發生，因為後端已經返回 401，但保留防禦性代碼）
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

        // 其他錯誤直接返回
        return Promise.reject(error)
    }
)

export default api

