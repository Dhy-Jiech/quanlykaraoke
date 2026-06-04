import dayjs from 'dayjs'

export const formatCurrency = (value: number | undefined | null): string => {
  if (value === undefined || value === null) return '0 ₫'
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND'
  }).format(value)
}

export const formatDate = (date: string | Date | null | undefined): string => {
  if (!date) return ''
  return dayjs(date).format('DD/MM/YYYY')
}

export const formatDateTime = (date: string | Date | null | undefined): string => {
  if (!date) return ''
  return dayjs(date).format('DD/MM/YYYY HH:mm')
}

export const calculateDuration = (start: string | Date, end: string | Date = new Date()): string => {
  const duration = dayjs(end).diff(dayjs(start), 'minute')
  const hours = Math.floor(duration / 60)
  const minutes = duration % 60
  
  if (hours > 0) {
    return `${hours}h ${minutes}m`
  }
  return `${minutes}m`
}
