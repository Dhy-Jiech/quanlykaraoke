<template>
  <div class="h-full flex gap-4 md:gap-6 flex-col lg:flex-row">
    <!-- Panel 1: Room & Booking Info -->
    <div class="w-full lg:w-1/3 bg-white rounded-xl shadow-sm border border-surface-border flex flex-col hidden sm:flex">
      <div class="p-5 border-b border-surface-border">
        <h2 class="text-xl font-bold bg-gradient-to-r from-primary to-primary-hover bg-clip-text text-transparent">
          {{ room?.name || 'Loading...' }}
        </h2>
        <p class="text-sm text-gray-500">{{ room?.type }} • Cap: {{ room?.capacity }}</p>
      </div>

      <div class="flex-1 p-5 overflow-auto space-y-6">
        <div v-if="room?.status === 'AVAILABLE'" class="space-y-4">
          <Button label="New Checkout / Walk-in" icon="pi pi-user-plus" class="w-full p-button-lg" @click="startBooking" />
          <p class="text-gray-500 text-sm text-center">Room is currently available.</p>
        </div>

        <div v-else-if="room?.status === 'OCCUPIED' && booking">
          <div class="bg-primary-50 p-4 rounded-xl border border-primary-100 mb-6">
            <h3 class="font-bold text-primary mb-2 flex justify-between items-center">
              Active Booking
              <span class="text-xs bg-white text-primary px-2 py-1 rounded-full shadow-sm">{{ durationText }} </span>
            </h3>
            <div class="space-y-2 text-sm">
              <p><span class="font-medium text-gray-600">Customer:</span> <span class="font-semibold">{{ booking.customerName || 'Walk-in' }}</span></p>
              <p><span class="font-medium text-gray-600">Guests:</span> {{ booking.guestCount }}</p>
              <p><span class="font-medium text-gray-600">Start Time:</span> {{ formatDateTime(booking.startTime) }}</p>
            </div>
          </div>
          <Button label="Checkout & Payment" icon="pi pi-check" severity="danger" class="w-full p-button-lg" @click="openCheckout" />
        </div>
      </div>
    </div>

    <!-- Panel 2: Menu / Ordering (if occupied) -->
    <div class="w-full lg:w-1/3 border border-surface-border rounded-xl bg-white flex flex-col flex-1" v-if="room?.status === 'OCCUPIED'">
       <div class="p-4 border-b border-surface-border bg-gray-50 rounded-t-xl">
         <h3 class="font-bold text-gray-800">Menu</h3>
       </div>
       <div class="flex-1 p-4 overflow-auto">
          <!-- Placeholder Menu -->
          <div class="text-center text-gray-500 mt-10">Menu Items Will Load Here...</div>
       </div>
    </div>

    <!-- Panel 3: Current Order (if occupied) -->
    <div class="w-full lg:w-1/3 border border-surface-border rounded-xl bg-white flex flex-col shadow-sm" v-if="room?.status === 'OCCUPIED'">
      <div class="p-4 border-b border-surface-border bg-gray-50 rounded-t-xl flex justify-between items-center">
        <h3 class="font-bold text-gray-800">Current Order</h3>
        <span class="text-xs text-primary font-bold bg-primary-100 px-2 py-1 rounded-md">{{ order?.items?.length || 0 }} Items</span>
      </div>
      <div class="flex-1 p-4 overflow-auto bg-gray-50/50">
        <!-- Order Items -->
      </div>
      <div class="p-4 border-t border-surface-border bg-white rounded-b-xl shadow-[0_-4px_6px_-1px_rgba(0,0,0,0.05)]">
        <div class="flex justify-between items-center mb-4">
          <span class="font-medium text-gray-600">Order Subtotal:</span>
          <span class="font-bold text-xl text-primary">{{ formatCurrency(order?.total) }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { roomService } from '../services/roomService'
import { bookingService } from '../services/bookingService'
import { useBookingTimer } from '../composables/useBookingTimer'
import { formatCurrency, formatDateTime } from '../utils/formatters'
import Button from 'primevue/button'

const route = useRoute()
const roomId = Number(route.params.id)

const room = ref<any>(null)
const booking = ref<any>(null)
const order = ref<any>(null)

const { durationText } = useBookingTimer(booking.value ? booking.value.startTime : null)

let timer: number
onMounted(async () => {
  await fetchRoom()
  timer = window.setInterval(fetchRoom, 30000)
})

onUnmounted(() => {
  clearInterval(timer)
})

const fetchRoom = async () => {
  try {
    const data: any = await roomService.getRoomById(roomId)
    room.value = data
    if (data.activeBookingId) {
      booking.value = {
        id: data.activeBookingId,
        customerName: data.currentCustomerName,
        startTime: data.bookingStartTime,
        guestCount: 2 // placeholder
      }
      // fetch order here...
    } else {
      booking.value = null
    }
  } catch (err) {
    console.error(err)
  }
}

const startBooking = () => {
  // modal open
}

const openCheckout = () => {
  // modal open
}
</script>
