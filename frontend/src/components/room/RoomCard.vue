<template>
  <div class="bg-white rounded-xl shadow-sm border border-surface-border p-5 hover:shadow-md transition-shadow cursor-pointer relative overflow-hidden flex flex-col h-[180px]">
    
    <!-- Status Stripe -->
    <div class="absolute top-0 left-0 right-0 h-1" :class="statusColorClass"></div>
    
    <div class="flex justify-between items-start mb-3">
      <div>
        <h3 class="font-bold text-lg text-gray-800">{{ room.name }}</h3>
        <p class="text-xs text-gray-500">{{ room.type }} • Cap: {{ room.capacity }}</p>
      </div>
      <Badge :value="room.status" :severity="statusSeverity" />
    </div>
    
    <div class="mt-auto">
      <div v-if="room.status === 'OCCUPIED' && room.bookingStartTime" class="flex justify-between items-end">
        <div>
          <p class="text-xs text-gray-500 font-medium mb-1">Customer</p>
          <p class="text-sm font-semibold truncate w-32">{{ room.currentCustomerName || 'Walk-in' }}</p>
        </div>
        <div class="text-right">
          <p class="text-xs text-gray-500 font-medium mb-1">Duration</p>
          <p class="text-sm font-bold text-primary">{{ durationText }}</p>
        </div>
      </div>
      <div v-else class="flex justify-between items-end">
        <p class="text-sm font-semibold text-gray-700">{{ formatCurrency(room.hourlyRate) }} / hr</p>
        <span class="text-xs text-gray-400 italic">Ready for booking</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import Badge from 'primevue/badge'
import { formatCurrency } from '../../utils/formatters'
import { useBookingTimer } from '../../composables/useBookingTimer'

const props = defineProps({
  room: {
    type: Object as () => any,
    required: true
  }
})

const { durationText } = useBookingTimer(() => (props.room.status === 'OCCUPIED' ? props.room.bookingStartTime : null))

const statusSeverity = computed(() => {
  switch(props.room.status) {
    case 'AVAILABLE': return 'success'
    case 'OCCUPIED': return 'danger'
    case 'CLEANING': return 'warning'
    case 'MAINTENANCE': return 'secondary'
    default: return 'info'
  }
})

const statusColorClass = computed(() => {
  switch(props.room.status) {
    case 'AVAILABLE': return 'bg-green-500'
    case 'OCCUPIED': return 'bg-red-500'
    case 'CLEANING': return 'bg-yellow-500'
    case 'MAINTENANCE': return 'bg-gray-500'
    default: return 'bg-blue-500'
  }
})
</script>
