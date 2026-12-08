import { ref, watch, toValue, onMounted, onUnmounted, type MaybeRefOrGetter } from 'vue'
import dayjs from 'dayjs'

export function useBookingTimer(startTime: MaybeRefOrGetter<string | null | undefined>) {
  const durationText = ref('00:00')
  const durationMinutes = ref(0)
  let timer: number | null = null

  const updateTimer = () => {
    const startVal = toValue(startTime)
    if (!startVal) {
      durationText.value = '00:00'
      durationMinutes.value = 0
      return
    }
    
    const now = dayjs()
    const start = dayjs(startVal)
    const diffSeconds = now.diff(start, 'second')
    
    if (diffSeconds < 0) {
      durationText.value = '00:00'
      durationMinutes.value = 0
      return
    }

    const hours = Math.floor(diffSeconds / 3600)
    const minutes = Math.floor((diffSeconds % 3600) / 60)
    
    durationMinutes.value = Math.floor(diffSeconds / 60)
    durationText.value = `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}`
  }

  watch(() => toValue(startTime), updateTimer, { immediate: true })

  onMounted(() => {
    updateTimer()
    timer = window.setInterval(updateTimer, 60000) // Update every minute
  })

  onUnmounted(() => {
    if (timer) clearInterval(timer)
  })

  return {
    durationText,
    durationMinutes
  }
}
