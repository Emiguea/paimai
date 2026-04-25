import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.response.use(
  response => response,
  error => {
    const message = error.response?.data || error.message || '请求失败'
    ElMessage.error(String(message))
    return Promise.reject(error)
  }
)

export const itemApi = {
  getAll: () => api.get('/items'),
  getById: (id) => api.get(`/items/${id}`),
  getOngoing: () => api.get('/items/status/ongoing'),
  getUpcoming: () => api.get('/items/status/upcoming'),
  getEnded: () => api.get('/items/status/ended'),
  create: (data) => api.post('/items', data),
  update: (id, data) => api.put(`/items/${id}`, data),
  publish: (id) => api.put(`/items/${id}/publish`),
  start: (id) => api.put(`/items/${id}/start`),
  end: (id) => api.put(`/items/${id}/end`),
  cancel: (id) => api.put(`/items/${id}/cancel`),
  delete: (id) => api.delete(`/items/${id}`)
}

export const bidApi = {
  getByItem: (itemId) => api.get(`/bids/item/${itemId}`),
  getByBidder: (bidderId) => api.get(`/bids/bidder/${bidderId}`),
  getHighest: (itemId) => api.get(`/bids/item/${itemId}/highest`),
  place: (itemId, bidderId, bidAmount) => api.post('/bids', {
    itemId,
    bidderId,
    bidAmount
  }),
  placeAuto: (itemId, bidderId) => api.post('/bids/auto', {
    itemId,
    bidderId
  })
}

export const orderApi = {
  getAll: () => api.get('/orders'),
  getById: (id) => api.get(`/orders/${id}`),
  getByOrderNo: (orderNo) => api.get(`/orders/order-no/${orderNo}`),
  getByBuyer: (buyerId) => api.get(`/orders/buyer/${buyerId}`),
  getBySeller: (sellerId) => api.get(`/orders/seller/${sellerId}`),
  createFromAuction: (itemId) => api.post(`/orders/from-auction/${itemId}`),
  confirmPayment: (id) => api.put(`/orders/${id}/confirm-payment`),
  complete: (id) => api.put(`/orders/${id}/complete`),
  cancel: (id) => api.put(`/orders/${id}/cancel`)
}

export const paymentApi = {
  getAll: () => api.get('/payments'),
  getById: (id) => api.get(`/payments/${id}`),
  getByPaymentNo: (paymentNo) => api.get(`/payments/payment-no/${paymentNo}`),
  getByOrder: (orderId) => api.get(`/payments/order/${orderId}`),
  create: (orderId, paymentMethod) => api.post('/payments', {
    orderId,
    paymentMethod
  }),
  success: (id, transactionId) => api.put(`/payments/${id}/success`, {
    transactionId
  }),
  fail: (id) => api.put(`/payments/${id}/fail`),
  refund: (id) => api.put(`/payments/${id}/refund`),
  cancel: (id) => api.put(`/payments/${id}/cancel`)
}

export default api
