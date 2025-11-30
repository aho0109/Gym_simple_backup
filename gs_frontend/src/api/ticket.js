/**
 * 票券 API
 */
import api from '@/utils/request'

/**
 * 查詢我的所有票券
 */
export function getMyTickets() {
  return api.get('/purchased-tickets/my-tickets')
}

/**
 * 查詢特定場域票券
 */
export function getMyTicketsByFacility(facility, params) {
  return api.get(`/purchased-tickets/my-tickets/${facility}`, { params })
}

/**
 * 查詢票券詳情
 */
export function getTicketDetail(ticketId) {
  return api.get(`/purchased-tickets/${ticketId}`)
}

/**
 * 暫停票券
 */
export function pauseTicket(ticketId) {
  return api.post(`/purchased-tickets/${ticketId}/pause`)
}

/**
 * 恢復票券
 */
export function resumeTicket(ticketId) {
  return api.post(`/purchased-tickets/${ticketId}/resume`)
}

