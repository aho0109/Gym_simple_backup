/**
 * 訂單 API
 */
import api from '@/utils/request'

/**
 * 建立訂單
 */
export function createOrder(data) {
    return api.post('/ticket-orders', data)
}

/**
 * 查詢我的訂單（分頁）
 */
export function getMyOrders(params) {
    return api.get('/ticket-orders/my-orders', { params })
}

/**
 * 查詢我的訂單（列表）
 */
export function getMyOrdersList(params) {
    return api.get('/ticket-orders/my-orders/list', { params })
}

/**
 * 查詢訂單詳情
 */
export function getOrderDetail(orderId) {
    return api.get(`/ticket-orders/${orderId}`)
}

/**
 * 取消訂單
 */
export function cancelOrder(orderId) {
    return api.post(`/ticket-orders/${orderId}/cancel`)
}

/**
 * 確認 0 元訂單
 */
export function confirmZeroOrder(orderId) {
    return api.post(`/payments/confirm-zero/${orderId}`)
}
