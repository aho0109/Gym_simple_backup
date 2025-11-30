/**
 * Token 檢查工具
 * 在瀏覽器 Console 執行此腳本來檢查 Token 狀態
 */

console.log('=== Token 狀態檢查 ===')

// 1. 檢查 localStorage
const accessToken = localStorage.getItem('accessToken')
const user = localStorage.getItem('user')

console.log('📦 localStorage:')
console.log('  accessToken:', accessToken ? (accessToken.substring(0, 30) + '...') : '❌ 不存在')
console.log('  user:', user || '❌ 不存在')

if (accessToken) {
  try {
    // 解析 JWT Token (不驗證簽名)
    const parts = accessToken.split('.')
    if (parts.length === 3) {
      const payload = JSON.parse(atob(parts[1]))
      console.log('\n📋 Token Payload:')
      console.log('  sub (email):', payload.sub)
      console.log('  iat (發行時間):', new Date(payload.iat * 1000).toLocaleString())
      console.log('  exp (過期時間):', new Date(payload.exp * 1000).toLocaleString())

      const now = Date.now() / 1000
      const isExpired = payload.exp < now
      console.log('  狀態:', isExpired ? '❌ 已過期' : '✅ 有效')

      if (isExpired) {
        const expiredMinutes = Math.floor((now - payload.exp) / 60)
        console.log('  過期了:', expiredMinutes, '分鐘')
      } else {
        const remainingMinutes = Math.floor((payload.exp - now) / 60)
        console.log('  剩餘時間:', remainingMinutes, '分鐘')
      }
    }
  } catch (e) {
    console.error('❌ Token 解析失敗:', e)
  }
}

// 2. 檢查 Cookie
console.log('\n🍪 Cookies:')
const cookies = document.cookie.split(';').map(c => c.trim())
const refreshToken = cookies.find(c => c.startsWith('refresh_token='))
console.log('  refresh_token:', refreshToken ? '✅ 存在' : '❌ 不存在')

if (refreshToken) {
  const tokenValue = refreshToken.split('=')[1]
  console.log('  值:', tokenValue.substring(0, 30) + '...')
}

// 3. 檢查認證狀態
console.log('\n🔐 認證狀態:')
if (accessToken && user) {
  console.log('  ✅ 應該已登入')
  const userData = JSON.parse(user)
  console.log('  使用者:', userData.name)
  console.log('  角色:', userData.role)
} else {
  console.log('  ❌ 未登入或資料不完整')
}

console.log('\n=== 檢查完成 ===')

// 如果 Token 過期，提示重新登入
if (accessToken) {
  try {
    const parts = accessToken.split('.')
    const payload = JSON.parse(atob(parts[1]))
    if (payload.exp < Date.now() / 1000) {
      console.warn('\n⚠️ Access Token 已過期！')
      console.log('請執行以下命令清除並重新登入：')
      console.log('localStorage.clear(); location.reload()')
    }
  } catch (e) {}
}

