import api from './api'

export const roomService = {
  getAllRooms() {
    return api.get('/rooms')
  },
  getRoomById(id: number) {
    return api.get(`/rooms/${id}`)
  },
  getAvailableRooms() {
    return api.get('/rooms/available')
  },
  createRoom(data: any) {
    return api.post('/rooms', data)
  },
  updateRoom(id: number, data: any) {
    return api.put(`/rooms/${id}`, data)
  },
  updateRoomStatus(id: number, status: string) {
    return api.patch(`/rooms/${id}/status`, null, { params: { status } })
  }
}
