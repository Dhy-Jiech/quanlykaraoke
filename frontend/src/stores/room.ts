import { defineStore } from 'pinia'
import { roomService } from '../services/roomService'

export const useRoomStore = defineStore('room', {
  state: () => ({
    rooms: [] as any[],
    loading: false,
    error: null as string | null
  }),
  actions: {
    async fetchRooms() {
      this.loading = true
      this.error = null
      try {
        const res: any = await roomService.getAllRooms()
        this.rooms = res
      } catch (e: any) {
        this.error = e.message || 'Failed to fetch rooms'
      } finally {
        this.loading = false
      }
    }
  }
})
