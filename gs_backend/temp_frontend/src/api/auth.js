/**
 * 認證相關 API
 */
import api from '@/utils/request'

/**
 * 註冊
 */
export function register(data) {
    return api.post('/auth/register', data)
}

/**
 * 登入
 */
export function login(data) {
    return api.post('/auth/login', data)
}

/**
 * 刷新 Token
 */
export function refreshToken() {
    // 後端會從 Cookie 中讀取 refreshToken
    return api.post('/auth/refresh', {})
}

/**
 * 登出
 */
export function logout() {
    // 後端會從 Cookie 中讀取 refreshToken
    return api.post('/auth/logout', {})
}

/**
 * 查詢個人資料
 */
export function getProfile() {
    return api.get('/members/me')
}

/**
 * Google OAuth 登入
 */
export function googleLogin(data) {
    return api.post('/oauth/google/login', data)
}

/**
 * 綁定 Google 帳號
 */
export function bindGoogle(data) {
    return api.post('/oauth/google/bind', data)
}

/**
 * 解綁 Google 帳號
 */
export function unbindGoogle() {
    return api.post('/oauth/google/unbind')
}

/**
 * 中央點數平台 OAuth 登入
 */
export function centralPointLogin(data) {
    return api.post('/oauth/central-point/login', data)
}

