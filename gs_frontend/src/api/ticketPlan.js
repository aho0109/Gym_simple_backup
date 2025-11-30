/**
 * 票券方案 API
 */
import api from '@/utils/request'

/**
 * 查詢所有上架方案
 */
export function getAllPlans() {
  return api.get('/ticket-plans')
}

/**
 * 查詢特定場域方案
 */
export function getPlansByFacility(facility) {
  return api.get(`/ticket-plans/facility/${facility}`)
}

/**
 * 查詢方案詳情
 */
export function getPlanDetail(planId) {
  return api.get(`/ticket-plans/${planId}`)
}

