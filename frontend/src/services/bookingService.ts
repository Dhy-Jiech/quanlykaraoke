import api from './api'

export const bookingService = {
  getAllBookings(status?: string) {
    return api.get('/bookings', { params: { status } })
  },
  getBookingById(id: number) {
    return api.get(`/bookings/${id}`)
  },
  createBooking(data: any) {
    return api.post('/bookings', data)
  },
  checkin(id: number) {
    return api.patch(`/bookings/${id}/checkin`)
  },
  checkout(id: number) {
    return api.patch(`/bookings/${id}/checkout`)
  },
  cancel(id: number) {
    return api.patch(`/bookings/${id}/cancel`)
  }
}
