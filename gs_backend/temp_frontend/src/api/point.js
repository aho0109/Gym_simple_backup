/**
 * 點數 API
 */
import api from '@/utils/request'

/**
 * 查詢我的點數帳戶
 */
export function getMyPointAccount() {
  return api.get('/point-accounts/my-account')
}

/**
 * 查詢點數異動記錄
 */
export function getMyPointLogs(params) {
  return api.get('/point-logs/my-logs', { params })
}

