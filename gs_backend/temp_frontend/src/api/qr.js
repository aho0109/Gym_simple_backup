/**
 * QR Code API
 */
import api from '@/utils/request'

/**
 * 產生 QR Code
 */
export function generateQr(data) {
  return api.post('/qr/generate', data)
}

