/**
 * 管理者 API
 */
import api from '@/utils/request'

// ============ 票券方案管理 ============

export function createTicketPlan(data) {
  return api.post('/admin/ticket-plans', data)
}

export function updateTicketPlan(planId, data) {
  return api.put(`/admin/ticket-plans/${planId}`, data)
}

export function activatePlan(planId) {
  return api.post(`/admin/ticket-plans/${planId}/activate`)
}

export function deactivatePlan(planId) {
  return api.post(`/admin/ticket-plans/${planId}/deactivate`)
}

export function getAllPlansAdmin(params) {
  return api.get('/admin/ticket-plans', { params })
}

export function deletePlan(planId) {
  return api.delete(`/admin/ticket-plans/${planId}`)
}

// ============ 回饋比率管理 ============

export function createRewardRate(data) {
  return api.post('/admin/reward-rates', data)
}

export function updateRewardRate(rateId, data) {
  return api.put(`/admin/reward-rates/${rateId}`, data)
}

export function getAllRewardRates(params) {
  return api.get('/admin/reward-rates', { params })
}

export function getAllRewardRatesList() {
  return api.get('/admin/reward-rates/list')
}

export function deleteRewardRate(rateId) {
  return api.delete(`/admin/reward-rates/${rateId}`)
}

// ============ 會員管理 ============

export function getAllMembers(params) {
  return api.get('/admin/members', { params })
}

export function getMemberDetail(memberId) {
  return api.get(`/admin/members/${memberId}`)
}

export function disableMember(memberId) {
  return api.put(`/admin/members/${memberId}/disable`)
}

export function enableMember(memberId) {
  return api.put(`/admin/members/${memberId}/enable`)
}

export function getMemberTickets(memberId) {
  return api.get(`/admin/members/${memberId}/tickets`)
}

export function getMemberEntries(memberId, params) {
  return api.get(`/admin/members/${memberId}/entries`, { params })
}

export function getMemberPointLogs(memberId, params) {
  return api.get(`/admin/members/${memberId}/point-logs`, { params })
}

export function getMemberOrders(memberId, params) {
  return api.get(`/admin/members/${memberId}/orders`, { params })
}

