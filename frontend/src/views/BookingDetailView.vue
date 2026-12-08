<template>
  <div class="h-full flex gap-4 md:gap-6 flex-col lg:flex-row overflow-hidden">
    <!-- Panel 1: Room & Booking Info -->
    <div class="w-full lg:w-1/3 bg-white rounded-xl shadow-sm border border-surface-border flex flex-col">
      <div class="p-5 border-b border-surface-border flex justify-between items-start">
        <div>
          <h2 class="text-xl font-bold text-gray-800">{{ room?.name || 'Loading...' }}</h2>
          <p class="text-sm text-gray-500">
            {{ room?.type }} • Cap: {{ room?.capacity }} • {{ formatCurrency(room?.hourlyRate) }}/hr
          </p>
        </div>
        <Button icon="pi pi-arrow-left" text rounded size="small" @click="router.push('/rooms')" />
      </div>

      <div class="flex-1 p-5 overflow-auto space-y-5">
        <div v-if="errorMsg" class="p-3 rounded-lg bg-red-50 text-red-600 text-sm border border-red-200">
          {{ errorMsg }}
        </div>
        <div v-if="successMsg" class="p-3 rounded-lg bg-green-50 text-green-700 text-sm border border-green-200">
          {{ successMsg }}
        </div>

        <div v-if="room?.status === 'AVAILABLE'" class="space-y-4">
          <Button label="Start Walk-in / Check-in" icon="pi pi-user-plus" class="w-full" @click="openBookingModal" />
          <p class="text-gray-500 text-sm text-center">Room is currently available.</p>
        </div>

        <div v-else-if="room?.status === 'CLEANING' || room?.status === 'MAINTENANCE'" class="space-y-4">
          <div class="p-4 rounded-xl bg-yellow-50 border border-yellow-200 text-sm text-yellow-800">
            Room is currently marked as <strong>{{ room.status }}</strong>.
          </div>
          <Button
            label="Mark Room Available"
            icon="pi pi-check-circle"
            severity="success"
            class="w-full"
            :loading="actionLoading"
            @click="markAvailable"
          />
        </div>

        <div v-else-if="room?.status === 'OCCUPIED' && booking" class="space-y-4">
          <div class="bg-blue-50 p-4 rounded-xl border border-blue-100">
            <h3 class="font-bold text-primary mb-2 flex justify-between items-center">
              Active Booking #{{ booking.id }}
              <span class="text-xs bg-white text-primary px-2.5 py-1 rounded-full shadow-sm">{{ durationText }}</span>
            </h3>
            <div class="space-y-1.5 text-sm">
              <p><span class="font-medium text-gray-600">Customer:</span> <span class="font-semibold">{{ booking.customerName || 'Walk-in' }}</span></p>
              <p><span class="font-medium text-gray-600">Guests:</span> {{ booking.guestCount }}</p>
              <p><span class="font-medium text-gray-600">Start Time:</span> {{ formatDateTime(booking.startTime) }}</p>
              <p v-if="booking.notes"><span class="font-medium text-gray-600">Notes:</span> {{ booking.notes }}</p>
            </div>
          </div>

          <Button
            label="Checkout & Payment"
            icon="pi pi-wallet"
            severity="danger"
            class="w-full"
            :loading="actionLoading"
            @click="openCheckout"
          />
          <Button
            label="Cancel Booking"
            icon="pi pi-times"
            severity="secondary"
            outlined
            class="w-full"
            :loading="actionLoading"
            @click="handleCancelBooking"
          />
        </div>
      </div>
    </div>

    <!-- Panel 2: Menu / Ordering (if occupied) -->
    <div v-if="room?.status === 'OCCUPIED'" class="w-full lg:w-1/3 border border-surface-border rounded-xl bg-white flex flex-col flex-1 overflow-hidden">
      <div class="p-4 border-b border-surface-border bg-gray-50 rounded-t-xl space-y-3">
        <div class="flex justify-between items-center">
          <h3 class="font-bold text-gray-800">Menu</h3>
          <InputText v-model="menuSearch" placeholder="Search item..." size="small" class="w-40" />
        </div>
        <div class="flex gap-2 overflow-x-auto pb-1">
          <button
            class="px-3 py-1 rounded-full text-xs font-medium whitespace-nowrap border"
            :class="selectedCategoryId === null ? 'bg-primary text-white border-primary' : 'bg-white text-gray-600 border-gray-200'"
            @click="selectedCategoryId = null"
          >
            All
          </button>
          <button
            v-for="cat in categories"
            :key="cat.id"
            class="px-3 py-1 rounded-full text-xs font-medium whitespace-nowrap border"
            :class="selectedCategoryId === cat.id ? 'bg-primary text-white border-primary' : 'bg-white text-gray-600 border-gray-200'"
            @click="selectedCategoryId = cat.id"
          >
            {{ cat.name }}
          </button>
        </div>
      </div>

      <div class="flex-1 p-4 overflow-auto space-y-2">
        <div v-if="filteredMenuItems.length === 0" class="text-center text-gray-400 py-8 text-sm">
          No menu items found.
        </div>
        <div
          v-for="item in filteredMenuItems"
          :key="item.id"
          class="p-3 rounded-lg border border-gray-100 hover:border-primary/40 flex justify-between items-center gap-2"
        >
          <div class="min-w-0">
            <p class="font-medium text-sm text-gray-800 truncate">{{ item.name }}</p>
            <p class="text-xs text-gray-500">
              {{ formatCurrency(item.price) }} • Stock: {{ item.stockQuantity }} {{ item.unit }}
            </p>
          </div>
          <Button
            icon="pi pi-plus"
            size="small"
            rounded
            :disabled="item.stockQuantity <= 0 || orderLoading"
            @click="addOrderItem(item.id)"
          />
        </div>
      </div>
    </div>

    <!-- Panel 3: Current Order (if occupied) -->
    <div v-if="room?.status === 'OCCUPIED'" class="w-full lg:w-1/3 border border-surface-border rounded-xl bg-white flex flex-col shadow-sm overflow-hidden">
      <div class="p-4 border-b border-surface-border bg-gray-50 rounded-t-xl flex justify-between items-center">
        <h3 class="font-bold text-gray-800">Current Order</h3>
        <span class="text-xs text-primary font-bold bg-blue-100 px-2 py-1 rounded-md">
          {{ order?.items?.length || 0 }} Items
        </span>
      </div>

      <div class="flex-1 p-4 overflow-auto bg-gray-50/50 space-y-2">
        <div v-if="!order?.items?.length" class="text-center text-gray-400 py-10 text-sm">
          No items ordered yet.
        </div>
        <div
          v-for="oi in order?.items || []"
          :key="oi.id"
          class="bg-white p-3 rounded-lg border border-gray-100 flex justify-between items-center gap-2"
        >
          <div class="min-w-0">
            <p class="font-medium text-sm text-gray-800 truncate">{{ oi.menuItemName }}</p>
            <p class="text-xs text-gray-500">{{ formatCurrency(oi.unitPrice) }} × {{ oi.quantity }} = {{ formatCurrency(oi.subtotal) }}</p>
          </div>
          <div class="flex items-center gap-1">
            <Button icon="pi pi-minus" text rounded size="small" :disabled="orderLoading" @click="changeOrderQty(oi, oi.quantity - 1)" />
            <span class="text-sm font-semibold w-6 text-center">{{ oi.quantity }}</span>
            <Button icon="pi pi-plus" text rounded size="small" :disabled="orderLoading" @click="changeOrderQty(oi, oi.quantity + 1)" />
            <Button icon="pi pi-trash" text rounded severity="danger" size="small" :disabled="orderLoading" @click="removeOrderItem(oi.id)" />
          </div>
        </div>
      </div>

      <div class="p-4 border-t border-surface-border bg-white rounded-b-xl">
        <div class="flex justify-between items-center">
          <span class="font-medium text-gray-600">Order Subtotal:</span>
          <span class="font-bold text-xl text-primary">{{ formatCurrency(order?.total) }}</span>
        </div>
      </div>
    </div>

    <!-- Start Booking Dialog -->
    <Dialog v-model:visible="bookingDialogVisible" header="Start Walk-in / Check-in" modal class="w-full max-w-md">
      <div class="space-y-4 pt-2">
        <div class="flex flex-col gap-1.5">
          <label class="text-sm font-medium text-gray-700">Customer (Optional)</label>
          <Select
            v-model="bookingForm.customerId"
            :options="customerOptions"
            optionLabel="label"
            optionValue="value"
            placeholder="Walk-in guest"
            showClear
            class="w-full"
          />
        </div>
        <div class="grid grid-cols-2 gap-3">
          <div class="flex flex-col gap-1.5">
            <label class="text-sm font-medium text-gray-700">Guests</label>
            <InputNumber v-model="bookingForm.guestCount" :min="1" :max="room?.capacity || 50" class="w-full" />
          </div>
          <div class="flex flex-col gap-1.5">
            <label class="text-sm font-medium text-gray-700">Expected Hours</label>
            <InputNumber v-model="bookingForm.durationHours" :min="1" :max="12" class="w-full" />
          </div>
        </div>
        <div class="flex flex-col gap-1.5">
          <label class="text-sm font-medium text-gray-700">Notes</label>
          <InputText v-model="bookingForm.notes" placeholder="Optional notes..." class="w-full" />
        </div>
      </div>
      <template #footer>
        <Button label="Cancel" text severity="secondary" @click="bookingDialogVisible = false" />
        <Button label="Create & Check-in" icon="pi pi-check" :loading="actionLoading" @click="submitBooking" />
      </template>
    </Dialog>

    <!-- Checkout & Payment Dialog -->
    <Dialog v-model:visible="checkoutDialogVisible" header="Checkout & Payment" modal class="w-full max-w-md">
      <div v-if="invoicePreview" class="space-y-4 pt-2">
        <div class="bg-gray-50 rounded-xl p-4 space-y-2 text-sm border border-gray-200">
          <div class="flex justify-between">
            <span class="text-gray-600">Room Charge:</span>
            <span class="font-medium">{{ formatCurrency(invoicePreview.roomCharge) }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-600">Food & Drinks:</span>
            <span class="font-medium">{{ formatCurrency(invoicePreview.foodCharge) }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-600">Loyalty Discount:</span>
            <span class="font-medium text-green-600">-{{ formatCurrency(invoicePreview.loyaltyDiscount) }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-600">VAT (10%):</span>
            <span class="font-medium">{{ formatCurrency(invoicePreview.taxAmount) }}</span>
          </div>
          <div class="flex justify-between pt-2 border-t border-gray-200 text-base font-bold">
            <span>Estimated Total:</span>
            <span class="text-primary">{{ formatCurrency(invoicePreview.totalAmount) }}</span>
          </div>
        </div>

        <div class="flex flex-col gap-1.5">
          <label class="text-sm font-medium text-gray-700">Payment Method</label>
          <Select
            v-model="paymentForm.paymentMethod"
            :options="paymentMethods"
            optionLabel="label"
            optionValue="value"
            class="w-full"
          />
        </div>

        <div class="flex flex-col gap-1.5">
          <label class="text-sm font-medium text-gray-700">Voucher Code (Optional)</label>
          <InputText v-model="paymentForm.voucherCode" placeholder="e.g. WELCOME10" class="w-full" />
        </div>

        <div class="flex flex-col gap-1.5">
          <label class="text-sm font-medium text-gray-700">Notes</label>
          <InputText v-model="paymentForm.notes" placeholder="Payment notes..." class="w-full" />
        </div>
      </div>

      <template #footer>
        <Button label="Cancel" text severity="secondary" @click="checkoutDialogVisible = false" />
        <Button label="Confirm Payment" icon="pi pi-check" severity="success" :loading="actionLoading" @click="submitPayment" />
      </template>
    </Dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'
import Button from 'primevue/button'
import Dialog from 'primevue/dialog'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import Select from 'primevue/select'
import { roomService } from '../services/roomService'
import { bookingService } from '../services/bookingService'
import { menuService } from '../services/menuService'
import { orderService } from '../services/orderService'
import { customerService } from '../services/customerService'
import { invoiceService, type PaymentPayload } from '../services/invoiceService'
import { useBookingTimer } from '../composables/useBookingTimer'
import { formatCurrency, formatDateTime } from '../utils/formatters'

const route = useRoute()
const router = useRouter()
const roomId = Number(route.params.id)

const room = ref<any>(null)
const booking = ref<any>(null)
const order = ref<any>(null)
const categories = ref<any[]>([])
const menuItems = ref<any[]>([])
const selectedCategoryId = ref<number | null>(null)
const menuSearch = ref('')

const errorMsg = ref('')
const successMsg = ref('')
const actionLoading = ref(false)
const orderLoading = ref(false)

const bookingDialogVisible = ref(false)
const customerOptions = ref<{ label: string; value: number }[]>([])
const bookingForm = ref({
  customerId: null as number | null,
  guestCount: 2,
  durationHours: 2,
  notes: ''
})

const checkoutDialogVisible = ref(false)
const invoicePreview = ref<any>(null)
const paymentForm = ref<PaymentPayload>({
  paymentMethod: 'CASH',
  voucherCode: '',
  notes: ''
})
const paymentMethods = [
  { label: 'Cash', value: 'CASH' },
  { label: 'Bank Transfer', value: 'TRANSFER' },
  { label: 'MoMo', value: 'MOMO' },
  { label: 'VNPay', value: 'VNPAY' },
  { label: 'ZaloPay', value: 'ZALOPAY' }
]

const { durationText } = useBookingTimer(() => booking.value?.startTime ?? null)

const filteredMenuItems = computed(() => {
  return menuItems.value.filter((item) => {
    const matchCategory = selectedCategoryId.value === null || item.category?.id === selectedCategoryId.value
    const matchSearch = !menuSearch.value || item.name.toLowerCase().includes(menuSearch.value.toLowerCase())
    return matchCategory && matchSearch
  })
})

let timer: number
onMounted(async () => {
  await Promise.all([fetchRoom(), fetchMenu()])
  timer = window.setInterval(fetchRoom, 30000)
})

onUnmounted(() => {
  clearInterval(timer)
})

const fetchMenu = async () => {
  try {
    const [cats, items]: any = await Promise.all([
      menuService.getCategories(true),
      menuService.getItems(undefined, true)
    ])
    categories.value = Array.isArray(cats) ? cats : []
    menuItems.value = Array.isArray(items) ? items : []
  } catch (err) {
    console.error(err)
  }
}

const fetchRoom = async () => {
  try {
    const data: any = await roomService.getRoomById(roomId)
    room.value = data
    if (data.activeBookingId) {
      const [bookingData, orderData]: any = await Promise.all([
        bookingService.getBookingById(data.activeBookingId),
        orderService.getOrder(data.activeBookingId).catch(() => null)
      ])
      booking.value = bookingData
      order.value = orderData
    } else {
      booking.value = null
      order.value = null
    }
  } catch (err: any) {
    errorMsg.value = err.message || 'Failed to load room details'
  }
}

const openBookingModal = async () => {
  errorMsg.value = ''
  bookingForm.value = { customerId: null, guestCount: 2, durationHours: 2, notes: '' }
  bookingDialogVisible.value = true
  try {
    const res: any = await customerService.search(undefined, 0, 50)
    const list = res?.content || []
    customerOptions.value = list.map((c: any) => ({
      label: `${c.fullName} (${c.phone})`,
      value: c.id
    }))
  } catch {
    customerOptions.value = []
  }
}

const submitBooking = async () => {
  actionLoading.value = true
  errorMsg.value = ''
  try {
    const now = dayjs()
    const created: any = await bookingService.createBooking({
      roomId,
      customerId: bookingForm.value.customerId,
      startTime: now.format('YYYY-MM-DDTHH:mm:ss'),
      endTime: now.add(bookingForm.value.durationHours, 'hour').format('YYYY-MM-DDTHH:mm:ss'),
      guestCount: bookingForm.value.guestCount,
      notes: bookingForm.value.notes || undefined
    })
    await bookingService.checkin(created.id)
    bookingDialogVisible.value = false
    successMsg.value = 'Checked in successfully!'
    await fetchRoom()
  } catch (err: any) {
    errorMsg.value = err.message || 'Failed to start booking'
  } finally {
    actionLoading.value = false
  }
}

const addOrderItem = async (menuItemId: number) => {
  if (!booking.value) return
  orderLoading.value = true
  errorMsg.value = ''
  try {
    order.value = await orderService.addItem(booking.value.id, { menuItemId, quantity: 1 })
    await fetchMenu()
  } catch (err: any) {
    errorMsg.value = err.message || 'Failed to add item'
  } finally {
    orderLoading.value = false
  }
}

const changeOrderQty = async (oi: any, newQty: number) => {
  if (!booking.value) return
  if (newQty <= 0) {
    await removeOrderItem(oi.id)
    return
  }
  orderLoading.value = true
  errorMsg.value = ''
  try {
    order.value = await orderService.updateItem(booking.value.id, oi.id, newQty)
    await fetchMenu()
  } catch (err: any) {
    errorMsg.value = err.message || 'Failed to update quantity'
  } finally {
    orderLoading.value = false
  }
}

const removeOrderItem = async (itemId: number) => {
  if (!booking.value) return
  orderLoading.value = true
  errorMsg.value = ''
  try {
    order.value = await orderService.removeItem(booking.value.id, itemId)
    await fetchMenu()
  } catch (err: any) {
    errorMsg.value = err.message || 'Failed to remove item'
  } finally {
    orderLoading.value = false
  }
}

const openCheckout = async () => {
  if (!booking.value) return
  actionLoading.value = true
  errorMsg.value = ''
  try {
    invoicePreview.value = await invoiceService.preview(booking.value.id)
    paymentForm.value = { paymentMethod: 'CASH', voucherCode: '', notes: '' }
    checkoutDialogVisible.value = true
  } catch (err: any) {
    errorMsg.value = err.message || 'Failed to load invoice preview'
  } finally {
    actionLoading.value = false
  }
}

const submitPayment = async () => {
  if (!booking.value) return
  actionLoading.value = true
  errorMsg.value = ''
  try {
    await invoiceService.pay(booking.value.id, {
      paymentMethod: paymentForm.value.paymentMethod,
      voucherCode: paymentForm.value.voucherCode?.trim() || undefined,
      notes: paymentForm.value.notes?.trim() || undefined
    })
    checkoutDialogVisible.value = false
    successMsg.value = 'Payment completed and room checked out!'
    await fetchRoom()
  } catch (err: any) {
    errorMsg.value = err.message || 'Payment failed'
  } finally {
    actionLoading.value = false
  }
}

const handleCancelBooking = async () => {
  if (!booking.value) return
  actionLoading.value = true
  errorMsg.value = ''
  try {
    await bookingService.cancel(booking.value.id)
    successMsg.value = 'Booking cancelled and stock restored.'
    await fetchRoom()
  } catch (err: any) {
    errorMsg.value = err.message || 'Failed to cancel booking'
  } finally {
    actionLoading.value = false
  }
}

const markAvailable = async () => {
  actionLoading.value = true
  errorMsg.value = ''
  try {
    await roomService.updateRoomStatus(roomId, 'AVAILABLE')
    successMsg.value = 'Room is now available.'
    await fetchRoom()
  } catch (err: any) {
    errorMsg.value = err.message || 'Failed to update room status'
  } finally {
    actionLoading.value = false
  }
}
</script>
