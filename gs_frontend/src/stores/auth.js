/**
 * 認證 Store
 * 管理登入狀態、Token、使用者資訊
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, logout as logoutApi, getProfile } from '@/api/auth'
import router from '@/router'

export const useAuthStore = defineStore('auth', () => {
    // ============ State ============
    const accessToken = ref(localStorage.getItem('accessToken') || '')
    const user = ref(null)

    // 初始化時從 localStorage 載入使用者資訊
    const savedUser = localStorage.getItem('user')
    if (savedUser) {
        try {
            user.value = JSON.parse(savedUser)
        } catch (e) {
            console.error('載入使用者資訊失敗', e)
        }
    }

    // ============ Getters ============
    const isLoggedIn = computed(() => !!accessToken.value)
    const isAdmin = computed(() => user.value?.role === 'ROLE_ADMIN')

    // ============ Actions ============

    /**
     * 登入
     */
    async function login(credentials) {
        try {
            console.log('=== 開始登入 ===')
            console.log('登入資料:', credentials)

            const response = await loginApi(credentials)

            console.log('=== 登入回應 ===')
            console.log('Status:', response.status)
            console.log('Response Data:', response.data)
            console.log('Response Headers:', response.headers)

            if (response.data.code === 200) {
                const { accessToken: newAccessToken, name, role, memberId } = response.data.apiData

                console.log('✅ 登入成功')
                console.log('memberId:', memberId)
                console.log('name:', name)
                console.log('role:', role)
                console.log('accessToken 原始長度:', newAccessToken?.length)

                // 重要：去除可能的空白字符
                const cleanToken = newAccessToken.trim()
                console.log('accessToken 清理後長度:', cleanToken.length)

                // 只保存 Access Token 到 localStorage
                // Refresh Token 由後端自動設置到 HttpOnly Cookie
                accessToken.value = cleanToken
                localStorage.setItem('accessToken', cleanToken)

                // 保存使用者資訊
                user.value = { memberId, name, role }
                localStorage.setItem('user', JSON.stringify({ memberId, name, role }))

                console.log('✅ 已保存到 localStorage')

                // 檢查 Cookie（延遲一下等瀏覽器設置）
                setTimeout(() => {
                    console.log('=== Cookie 檢查 ===')
                    console.log('document.cookie:', document.cookie)
                    console.log('localStorage.accessToken:', localStorage.getItem('accessToken')?.substring(0, 20) + '...')
                    console.log('localStorage.user:', localStorage.getItem('user'))
                }, 200)

                return { success: true }
            } else {
                console.error('❌ 登入失敗:', response.data.message)
                return { success: false, message: response.data.message }
            }
        } catch (error) {
            console.error('❌ 登入異常:', error)
            console.error('錯誤詳情:', error.response)
            return {
                success: false,
                message: error.response?.data?.message || '登入失敗'
            }
        }
    }

    /**
     * 註冊
     */
    async function register(data) {
        try {
            const response = await registerApi(data)

            if (response.data.code === 200) {
                const { accessToken: newAccessToken, name, role, memberId } = response.data.apiData

                // 去除空白字符
                const cleanToken = newAccessToken.trim()

                // 只保存 Access Token
                accessToken.value = cleanToken
                localStorage.setItem('accessToken', cleanToken)

                // 保存使用者資訊
                user.value = { memberId, name, role }
                localStorage.setItem('user', JSON.stringify({ memberId, name, role }))

                return { success: true }
            } else {
                return { success: false, message: response.data.message }
            }
        } catch (error) {
            return {
                success: false,
                message: error.response?.data?.message || '註冊失敗'
            }
        }
    }

    /**
     * 登出
     */
    async function logout() {
        console.log('=== 開始登出 ===')
        try {
            // 後端會從 Cookie 中讀取 refreshToken 並清除
            const response = await logoutApi({})
            console.log('登出回應:', response.data)
        } catch (error) {
            console.error('登出請求失敗', error)
        } finally {
            // 清除本地資料
            accessToken.value = ''
            user.value = null
            localStorage.removeItem('accessToken')
            localStorage.removeItem('user')

            console.log('✅ 已清除 localStorage')
            console.log('🍪 後端應該已清除 Cookie 中的 refresh_token')

            // 檢查 Cookie 是否還存在
            setTimeout(() => {
                const cookies = document.cookie
                console.log('當前 Cookies:', cookies)
                if (cookies.includes('refresh_token')) {
                    console.warn('⚠️ refresh_token 還在 Cookie 中，可能後端沒有正確清除')
                } else {
                    console.log('✅ refresh_token 已從 Cookie 清除')
                }
            }, 100)

            router.push('/login')
        }
    }

    /**
     * 載入使用者資料
     */
    async function loadUser() {
        if (!accessToken.value) {
            return
        }

        try {
            const response = await getProfile()
            if (response.data.code === 200) {
                user.value = response.data.apiData
            }
        } catch (error) {
            console.error('載入使用者資料失敗', error)
        }
    }

    /**
     * OAuth 登入
     */
    function setAuthData(authData) {
        const { accessToken: newAccessToken, name, role, memberId } = authData

        // 去除空白字符
        const cleanToken = newAccessToken.trim()

        accessToken.value = cleanToken
        localStorage.setItem('accessToken', cleanToken)

        user.value = { memberId, name, role }
        localStorage.setItem('user', JSON.stringify({ memberId, name, role }))
    }

    return {
        // State
        accessToken,
        user,
        // Getters
        isLoggedIn,
        isAdmin,
        // Actions
        login,
        register,
        logout,
        loadUser,
        setAuthData
    }
})

