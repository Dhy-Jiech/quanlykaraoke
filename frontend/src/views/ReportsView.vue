<template>
  <div class="h-full flex flex-col overflow-auto">
    <div class="flex flex-wrap justify-between items-center gap-3 mb-6">
      <div>
        <h2 class="text-2xl font-bold text-gray-800">Reports & Analytics</h2>
        <p class="text-sm text-gray-500">Revenue summary, top-selling menu items, and top customers</p>
      </div>
      <div class="flex flex-wrap gap-2 items-center">
        <InputText v-model="fromDate" type="date" size="small" />
        <span class="text-gray-400 text-sm">to</span>
        <InputText v-model="toDate" type="date" size="small" />
        <Button label="Apply" icon="pi pi-filter" size="small" :loading="loading" @click="loadReports" />
      </div>
    </div>

    <div v-if="error" class="bg-red-50 text-red-600 p-3 rounded-xl border border-red-200 mb-5 text-sm">
      {{ error }}
    </div>

    <!-- Revenue Highlight Card -->
    <div class="bg-white p-6 rounded-xl shadow-sm border border-surface-border mb-6 flex justify-between items-center">
      <div>
        <p class="text-sm text-gray-500 font-medium mb-1">
          Total Revenue ({{ fromDate }} → {{ toDate }})
        </p>
        <h3 class="text-3xl font-bold text-primary">{{ formatCurrency(revenue) }}</h3>
      </div>
      <div class="w-14 h-14 rounded-full bg-green-100 text-green-600 flex justify-center items-center">
        <i class="pi pi-chart-line text-2xl"></i>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 flex-1">
      <!-- Top Selling Menu Items -->
      <div class="bg-white rounded-xl shadow-sm border border-surface-border p-5 flex flex-col">
        <h3 class="font-bold text-gray-800 mb-4 flex items-center gap-2">
          <i class="pi pi-star text-yellow-500"></i>
          Top Selling Menu Items
        </h3>
        <div v-if="loading" class="flex justify-center py-10">
          <i class="pi pi-spin pi-spinner text-2xl text-primary"></i>
        </div>
        <div v-else-if="topItems.length === 0" class="text-center text-gray-400 py-10 text-sm">
          No sales recorded in this period.
        </div>
        <div v-else class="divide-y divide-gray-100">
          <div v-for="(entry, idx) in topItems" :key="idx" class="py-3 flex justify-between items-center text-sm">
            <div class="flex items-center gap-3">
              <span class="w-6 h-6 rounded-full bg-gray-100 text-gray-600 text-xs font-bold flex items-center justify-center">
                {{ idx + 1 }}
              </span>
              <div>
                <p class="font-semibold text-gray-800">{{ entry.name }}</p>
                <p class="text-xs text-gray-400">{{ formatCurrency(entry.price) }} / {{ entry.unit }}</p>
              </div>
            </div>
            <span class="font-bold text-primary">{{ entry.totalQty }} sold</span>
          </div>
        </div>
      </div>

      <!-- Top Customers -->
      <div class="bg-white rounded-xl shadow-sm border border-surface-border p-5 flex flex-col">
        <h3 class="font-bold text-gray-800 mb-4 flex items-center gap-2">
          <i class="pi pi-crown text-amber-500"></i>
          Top Customers
        </h3>
        <div v-if="loading" class="flex justify-center py-10">
          <i class="pi pi-spin pi-spinner text-2xl text-primary"></i>
        </div>
        <div v-else-if="topCustomers.length === 0" class="text-center text-gray-400 py-10 text-sm">
          No customer spending data yet.
        </div>
        <div v-else class="divide-y divide-gray-100">
          <div v-for="(c, idx) in topCustomers" :key="c.id || idx" class="py-3 flex justify-between items-center text-sm">
            <div class="flex items-center gap-3">
              <span class="w-6 h-6 rounded-full bg-gray-100 text-gray-600 text-xs font-bold flex items-center justify-center">
                {{ idx + 1 }}
              </span>
              <div>
                <p class="font-semibold text-gray-800">{{ c.fullName }}</p>
                <p class="text-xs text-gray-400">{{ c.phone }} • {{ c.membershipTier }}</p>
              </div>
            </div>
            <div class="text-right">
              <p class="font-bold text-gray-800">{{ formatCurrency(c.totalSpent) }}</p>
              <p class="text-xs text-primary">{{ c.loyaltyPoints }} pts</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import dayjs from 'dayjs'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import { reportService } from '../services/reportService'
import { formatCurrency } from '../utils/formatters'

const loading = ref(false)
const error = ref('')
const fromDate = ref(dayjs().startOf('month').format('YYYY-MM-DD'))
const toDate = ref(dayjs().format('YYYY-MM-DD'))

const revenue = ref(0)
const topItems = ref<{ name: string; price: number; unit: string; totalQty: number }[]>([])
const topCustomers = ref<any[]>([])

const loadReports = async () => {
  loading.value = true
  error.value = ''
  try {
    const fromIso = `${fromDate.value}T00:00:00`
    const toIso = `${toDate.value}T23:59:59`

    const [revRes, itemsRes, custRes]: any = await Promise.all([
      reportService.getRevenue(fromIso, toIso),
      reportService.getTopSellingItems(fromIso, toIso, 10),
      reportService.getTopCustomers(10)
    ])

    revenue.value = Number(revRes) || 0

    const rawItems = itemsRes?.content || []
    topItems.value = rawItems.map((row: any) => {
      if (Array.isArray(row)) {
        const item = row[0] || {}
        return {
          name: item.name || 'Unknown Item',
          price: Number(item.price) || 0,
          unit: item.unit || 'item',
          totalQty: Number(row[1]) || 0
        }
      }
      return {
        name: row?.name || 'Unknown Item',
        price: Number(row?.price) || 0,
        unit: row?.unit || 'item',
        totalQty: Number(row?.totalQty) || 0
      }
    })

    topCustomers.value = custRes?.content || []
  } catch (err: any) {
    error.value = err.message || 'Failed to load reports'
  } finally {
    loading.value = false
  }
}

onMounted(loadReports)
</script>
