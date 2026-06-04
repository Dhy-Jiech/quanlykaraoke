<template>
  <div class="h-full flex flex-col">
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-2xl font-bold text-gray-800">Rooms Management</h2>
      <div class="flex gap-3 items-center">
        <span class="flex items-center gap-2 text-sm">
          <div class="w-3 h-3 rounded-full bg-green-500"></div> Available
        </span>
        <span class="flex items-center gap-2 text-sm">
          <div class="w-3 h-3 rounded-full bg-red-500"></div> Occupied
        </span>
        <span class="flex items-center gap-2 text-sm">
          <div class="w-3 h-3 rounded-full bg-yellow-500"></div> Cleaning
        </span>
      </div>
    </div>

    <div v-if="roomStore.loading" class="flex justify-center flex-1 items-center">
      <i class="pi pi-spin pi-spinner text-4xl text-primary"></i>
    </div>
    
    <div v-else-if="roomStore.error" class="bg-red-50 text-red-600 p-4 rounded-lg">
      {{ roomStore.error }}
    </div>

    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6 overflow-auto pb-4">
      <RoomCard 
        v-for="room in roomStore.rooms" 
        :key="room.id" 
        :room="room" 
        @click="goToRoom(room.id)" 
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useRoomStore } from '../stores/room'
import RoomCard from '../components/room/RoomCard.vue'

const router = useRouter()
const roomStore = useRoomStore()

onMounted(() => {
  roomStore.fetchRooms()
})

const goToRoom = (id: number) => {
  router.push(`/rooms/${id}`)
}
</script>
