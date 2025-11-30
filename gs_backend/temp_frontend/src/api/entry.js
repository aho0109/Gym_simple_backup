/**
 * 進場記錄 API
 */
import api from '@/utils/request'

/**
 * 查詢我的進場記錄（分頁）
 */
export function getMyEntryLogs(params) {
  return api.get('/entry-logs/my-logs', { params })
}

/**
 * 查詢特定場域進場記錄
 */
export function getMyEntryLogsByFacility(facility, params) {
  return api.get(`/entry-logs/my-logs/${facility}`, { params })
}

