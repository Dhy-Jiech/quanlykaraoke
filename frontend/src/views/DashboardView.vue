<template>
  <div class="h-full flex flex-col overflow-auto">
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-2xl font-bold text-gray-800">Dashboard Overview</h2>
      <Button label="Refresh" icon="pi pi-refresh" outlined size="small" :loading="loading" @click="loadDashboard" />
    </div>

    <div v-if="error" class="bg-red-50 text-red-600 p-4 rounded-xl border border-red-200 mb-6 text-sm">
      {{ error }}
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-4 gap-5 mb-6">
      <div class="bg-white p-5 rounded-xl shadow-sm border border-surface-border flex justify-between items-center">
        <div>
          <p class="text-sm text-gray-500 font-medium mb-1">Today's Revenue</p>
          <h3 class="text-2xl font-bold text-gray-800">{{ formatCurrency(summary.todayRevenue) }}</h3>
        </div>
        <div class="w-12 h-12 rounded-full bg-green-100 text-green-600 flex justify-center items-center">
          <i class="pi pi-wallet text-xl"></i>
        </div>
      </div>

      <div class="bg-white p-5 rounded-xl shadow-sm border border-surface-border flex justify-between items-center">
        <div>
          <p class="text-sm text-gray-500 font-medium mb-1">Active Rooms</p>
          <h3 class="text-2xl font-bold text-gray-800">
            {{ summary.activeRooms }}
            <span class="text-sm font-normal text-gray-400">/ {{ summary.activeRooms + summary.availableRooms }} ready</span>
          </h3>
        </div>
        <div class="w-12 h-12 rounded-full bg-blue-100 text-blue-600 flex justify-center items-center">
          <i class="pi pi-users text-xl"></i>
        </div>
      </div>

      <div class="bg-white p-5 rounded-xl shadow-sm border border-surface-border flex justify-between items-center">
        <div>
          <p class="text-sm text-gray-500 font-medium mb-1">Paid Invoices Today</p>
          <h3 class="text-2xl font-bold text-gray-800">{{ summary.paidInvoicesToday }}</h3>
        </div>
        <div class="w-12 h-12 rounded-full bg-purple-100 text-purple-600 flex justify-center items-center">
          <i class="pi pi-receipt text-xl"></i>
        </div>
      </div>

      <div class="bg-white p-5 rounded-xl shadow-sm border border-surface-border flex justify-between items-center">
        <div>
          <p class="text-sm text-gray-500 font-medium mb-1">Low Stock Alerts</p>
          <h3 class="text-2xl font-bold text-gray-800">{{ lowStockItems.length }} Items</h3>
        </div>
        <div class="w-12 h-12 rounded-full bg-orange-100 text-orange-600 flex justify-center items-center">
          <i class="pi pi-bell text-xl"></i>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 flex-1">
      <!-- Low Stock Alerts List -->
      <div class="bg-white rounded-xl shadow-sm border border-surface-border p-5 flex flex-col">
        <div class="flex justify-between items-center mb-4">
          <h3 class="font-bold text-gray-800 flex items-center gap-2">
            <i class="pi pi-exclamation-triangle text-orange-500"></i>
            Low Stock Items
          </h3>
          <router-link to="/menu" class="text-sm text-primary hover:underline">View Menu</router-link>
        </div>

        <div v-if="loading" class="flex-1 flex justify-center items-center py-8">
          <i class="pi pi-spin pi-spinner text-2xl text-primary"></i>
        </div>
        <div v-else-if="lowStockItems.length === 0" class="flex-1 flex flex-col justify-center items-center text-gray-400 py-8">
          <i class="pi pi-check-circle text-4xl text-green-400 mb-2"></i>
          <p class="text-sm">All menu items have healthy stock levels.</p>
        </div>
        <div v-else class="divide-y divide-gray-100 overflow-auto max-h-72">
          <div v-for="item in lowStockItems" :key="item.id" class="py-3 flex justify-between items-center">
            <div>
              <p class="font-medium text-gray-800">{{ item.name }}</p>
              <p class="text-xs text-gray-500">Threshold: {{ item.lowStockThreshold }} {{ item.unit }}</p>
            </div>
            <span class="px-2.5 py-1 rounded-full text-xs font-semibold bg-orange-100 text-orange-700">
              {{ item.stockQuantity }} {{ item.unit }} left
            </span>
          </div>
        </div>
      </div>

      <!-- Quick Actions -->
      <div class="bg-white rounded-xl shadow-sm border border-surface-border p-5 flex flex-col">
        <h3 class="font-bold text-gray-800 mb-4">Quick Navigation</h3>
        <div class="grid grid-cols-2 gap-4 flex-1">
          <router-link to="/rooms" class="p-4 rounded-xl border border-surface-border hover:border-primary hover:bg-primary-50/40 transition flex flex-col justify-center items-center text-center gap-2">
            <i class="pi pi-box text-2xl text-primary"></i>
            <span class="font-semibold text-gray-800">Manage Rooms</span>
            <span class="text-xs text-gray-500">{{ summary.availableRooms }} available now</span>
          </router-link>

          <router-link to="/customers" class="p-4 rounded-xl border border-surface-border hover:border-primary hover:bg-primary-50/40 transition flex flex-col justify-center items-center text-center gap-2">
            <i class="pi pi-users text-2xl text-primary"></i>
            <span class="font-semibold text-gray-800">Customers</span>
            <span class="text-xs text-gray-500">Loyalty & profiles</span>
          </router-link>

          <router-link to="/invoices" class="p-4 rounded-xl border border-surface-border hover:border-primary hover:bg-primary-50/40 transition flex flex-col justify-center items-center text-center gap-2">
            <i class="pi pi-file text-2xl text-primary"></i>
            <span class="font-semibold text-gray-800">Invoices</span>
            <span class="text-xs text-gray-500">History & PDFs</span>
          </router-link>

          <router-link to="/reports" class="p-4 rounded-xl border border-surface-border hover:border-primary hover:bg-primary-50/40 transition flex flex-col justify-center items-center text-center gap-2">
            <i class="pi pi-chart-bar text-2xl text-primary"></i>
            <span class="font-semibold text-gray-800">Reports</span>
            <span class="text-xs text-gray-500">Revenue & top items</span>
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import Button from 'primevue/button'
import { dashboardService, type DashboardSummary } from '../services/dashboardService'
import { formatCurrency } from '../utils/formatters'

const loading = ref(false)
const error = ref('')
const summary = ref<DashboardSummary>({
  todayRevenue: 0,
  activeRooms: 0,
  paidInvoicesToday: 0,
  availableRooms: 0
})
const lowStockItems = ref<any[]>([])

const loadDashboard = async () => {
  loading.value = true
  error.value = ''
  try {
    const [summaryRes, lowStockRes] = await Promise.all([
      dashboardService.getSummary(),
      dashboardService.getLowStockItems()
    ])
    summary.value = summaryRes
    lowStockItems.value = Array.isArray(lowStockRes) ? lowStockRes : []
  } catch (err: any) {
    error.value = err.message || 'Failed to load dashboard data'
  } finally {
    loading.value = false
  }
}

onMounted(loadDashboard)
</script>
