import api from './api'

export const orderService = {
  getOrder(bookingId: number) {
    return api.get(`/orders/${bookingId}`)
  },
  addItem(bookingId: number, data: { menuItemId: number, quantity: number, note?: string }) {
    return api.post(`/orders/${bookingId}/items`, data)
  },
  updateItem(bookingId: number, itemId: number, quantity: number) {
    return api.put(`/orders/${bookingId}/items/${itemId}`, null, { params: { quantity } })
  },
  removeItem(bookingId: number, itemId: number) {
    return api.delete(`/orders/${bookingId}/items/${itemId}`)
  }
}
