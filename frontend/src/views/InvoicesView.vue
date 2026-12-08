<template>
  <div class="h-full flex flex-col overflow-hidden">
    <div class="flex flex-wrap justify-between items-center gap-3 mb-5">
      <div>
        <h2 class="text-2xl font-bold text-gray-800">Invoices</h2>
        <p class="text-sm text-gray-500">{{ filteredInvoices.length }} invoices</p>
      </div>
      <div class="flex gap-2 items-center">
        <Select
          v-model="statusFilter"
          :options="statusOptions"
          optionLabel="label"
          optionValue="value"
          size="small"
          class="w-36"
        />
        <Button label="Refresh" icon="pi pi-refresh" outlined size="small" :loading="loading" @click="fetchInvoices" />
      </div>
    </div>

    <div v-if="error" class="bg-red-50 text-red-600 p-3 rounded-xl border border-red-200 mb-4 text-sm">
      {{ error }}
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-surface-border flex-1 overflow-auto">
      <div v-if="loading" class="flex justify-center items-center py-16">
        <i class="pi pi-spin pi-spinner text-3xl text-primary"></i>
      </div>
      <table v-else class="w-full text-left border-collapse">
        <thead class="bg-gray-50 border-b border-surface-border sticky top-0">
          <tr class="text-xs uppercase text-gray-500">
            <th class="py-3 px-4">Invoice / Booking</th>
            <th class="py-3 px-4 text-right">Room</th>
            <th class="py-3 px-4 text-right">Food</th>
            <th class="py-3 px-4 text-right">Discount</th>
            <th class="py-3 px-4 text-right">Total</th>
            <th class="py-3 px-4 text-center">Method</th>
            <th class="py-3 px-4 text-center">Status</th>
            <th class="py-3 px-4">Paid At</th>
            <th class="py-3 px-4 text-center">PDF</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-100 text-sm">
          <tr v-if="filteredInvoices.length === 0">
            <td colspan="9" class="py-12 text-center text-gray-400">No invoices found.</td>
          </tr>
          <tr v-for="inv in filteredInvoices" :key="inv.id" class="hover:bg-gray-50/70">
            <td class="py-3 px-4">
              <p class="font-semibold text-gray-800">#{{ inv.id }}</p>
              <p class="text-xs text-gray-400">Booking #{{ inv.bookingId }}</p>
            </td>
            <td class="py-3 px-4 text-right text-gray-700">{{ formatCurrency(inv.roomCharge) }}</td>
            <td class="py-3 px-4 text-right text-gray-700">{{ formatCurrency(inv.foodCharge) }}</td>
            <td class="py-3 px-4 text-right text-green-600">-{{ formatCurrency(inv.discountAmount) }}</td>
            <td class="py-3 px-4 text-right font-bold text-gray-900">{{ formatCurrency(inv.totalAmount) }}</td>
            <td class="py-3 px-4 text-center text-xs font-medium text-gray-600">{{ inv.paymentMethod || '-' }}</td>
            <td class="py-3 px-4 text-center">
              <Badge :value="inv.paymentStatus" :severity="statusSeverity(inv.paymentStatus)" />
            </td>
            <td class="py-3 px-4 text-xs text-gray-500">{{ formatDateTime(inv.paidAt) || '-' }}</td>
            <td class="py-3 px-4 text-center">
              <Button
                icon="pi pi-file-pdf"
                text
                rounded
                severity="danger"
                size="small"
                :loading="downloadingId === inv.bookingId"
                @click="downloadInvoicePdf(inv.bookingId)"
              />
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import Button from 'primevue/button'
import Select from 'primevue/select'
import Badge from 'primevue/badge'
import { invoiceService } from '../services/invoiceService'
import { formatCurrency, formatDateTime } from '../utils/formatters'

const loading = ref(false)
const error = ref('')
const invoices = ref<any[]>([])
const statusFilter = ref('ALL')
const downloadingId = ref<number | null>(null)

const statusOptions = [
  { label: 'All Status', value: 'ALL' },
  { label: 'Paid', value: 'PAID' },
  { label: 'Pending', value: 'PENDING' },
  { label: 'Refunded', value: 'REFUNDED' }
]

const filteredInvoices = computed(() => {
  if (statusFilter.value === 'ALL') return invoices.value
  return invoices.value.filter((i) => i.paymentStatus === statusFilter.value)
})

const statusSeverity = (status: string) => {
  switch (status) {
    case 'PAID': return 'success'
    case 'PENDING': return 'warning'
    case 'REFUNDED': return 'danger'
    default: return 'info'
  }
}

const fetchInvoices = async () => {
  loading.value = true
  error.value = ''
  try {
    const res = await invoiceService.getAll()
    invoices.value = Array.isArray(res) ? res : []
  } catch (err: any) {
    error.value = err.message || 'Failed to load invoices'
  } finally {
    loading.value = false
  }
}

const downloadInvoicePdf = async (bookingId: number) => {
  downloadingId.value = bookingId
  error.value = ''
  try {
    await invoiceService.downloadPdf(bookingId)
  } catch (err: any) {
    error.value = err.message || 'Failed to download PDF'
  } finally {
    downloadingId.value = null
  }
}

onMounted(fetchInvoices)
</script>
