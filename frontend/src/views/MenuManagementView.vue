<template>
  <div class="h-full flex flex-col overflow-hidden">
    <div class="flex flex-wrap justify-between items-center gap-3 mb-5">
      <div>
        <h2 class="text-2xl font-bold text-gray-800">Menu Management</h2>
        <p class="text-sm text-gray-500">{{ filteredItems.length }} items displayed</p>
      </div>
      <div class="flex gap-2 items-center">
        <InputText v-model="search" placeholder="Search menu..." size="small" />
        <Button label="Refresh" icon="pi pi-refresh" outlined size="small" :loading="loading" @click="loadMenu" />
      </div>
    </div>

    <!-- Category Filter -->
    <div class="flex gap-2 overflow-x-auto pb-3 mb-3">
      <button
        class="px-3.5 py-1.5 rounded-full text-xs font-medium whitespace-nowrap border transition"
        :class="selectedCategoryId === null ? 'bg-primary text-white border-primary' : 'bg-white text-gray-600 border-gray-200 hover:border-primary'"
        @click="selectCategory(null)"
      >
        All Categories
      </button>
      <button
        v-for="cat in categories"
        :key="cat.id"
        class="px-3.5 py-1.5 rounded-full text-xs font-medium whitespace-nowrap border transition"
        :class="selectedCategoryId === cat.id ? 'bg-primary text-white border-primary' : 'bg-white text-gray-600 border-gray-200 hover:border-primary'"
        @click="selectCategory(cat.id)"
      >
        {{ cat.name }}
      </button>
    </div>

    <div v-if="error" class="bg-red-50 text-red-600 p-4 rounded-xl border border-red-200 mb-4 text-sm">
      {{ error }}
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-surface-border flex-1 overflow-auto">
      <div v-if="loading" class="flex justify-center items-center py-16">
        <i class="pi pi-spin pi-spinner text-3xl text-primary"></i>
      </div>
      <table v-else class="w-full text-left border-collapse">
        <thead class="bg-gray-50 border-b border-surface-border sticky top-0">
          <tr class="text-xs uppercase text-gray-500">
            <th class="py-3 px-4">Item</th>
            <th class="py-3 px-4">Category</th>
            <th class="py-3 px-4 text-right">Price</th>
            <th class="py-3 px-4 text-right">Cost</th>
            <th class="py-3 px-4 text-center">Stock</th>
            <th class="py-3 px-4 text-center">Status</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-100 text-sm">
          <tr v-if="filteredItems.length === 0">
            <td colspan="6" class="py-12 text-center text-gray-400">No menu items match your filter.</td>
          </tr>
          <tr v-for="item in filteredItems" :key="item.id" class="hover:bg-gray-50/70">
            <td class="py-3 px-4">
              <p class="font-semibold text-gray-800">{{ item.name }}</p>
              <p v-if="item.description" class="text-xs text-gray-400 truncate max-w-xs">{{ item.description }}</p>
            </td>
            <td class="py-3 px-4 text-gray-600">{{ item.category?.name || '-' }}</td>
            <td class="py-3 px-4 text-right font-semibold text-gray-800">{{ formatCurrency(item.price) }}</td>
            <td class="py-3 px-4 text-right text-gray-500">{{ formatCurrency(item.costPrice) }}</td>
            <td class="py-3 px-4 text-center">
              <span
                class="px-2.5 py-1 rounded-full text-xs font-semibold"
                :class="item.stockQuantity <= item.lowStockThreshold ? 'bg-orange-100 text-orange-700' : 'bg-gray-100 text-gray-700'"
              >
                {{ item.stockQuantity }} {{ item.unit }}
              </span>
            </td>
            <td class="py-3 px-4 text-center">
              <Badge :value="item.isAvailable ? 'Available' : 'Unavailable'" :severity="item.isAvailable ? 'success' : 'secondary'" />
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
import InputText from 'primevue/inputtext'
import Badge from 'primevue/badge'
import { menuService } from '../services/menuService'
import { formatCurrency } from '../utils/formatters'

const loading = ref(false)
const error = ref('')
const categories = ref<any[]>([])
const items = ref<any[]>([])
const selectedCategoryId = ref<number | null>(null)
const search = ref('')

const filteredItems = computed(() => {
  if (!search.value.trim()) return items.value
  const q = search.value.trim().toLowerCase()
  return items.value.filter(
    (item) => item.name?.toLowerCase().includes(q) || item.description?.toLowerCase().includes(q)
  )
})

const loadMenu = async () => {
  loading.value = true
  error.value = ''
  try {
    const [catsRes, itemsRes]: any = await Promise.all([
      menuService.getCategories(),
      menuService.getItems(selectedCategoryId.value ?? undefined)
    ])
    categories.value = Array.isArray(catsRes) ? catsRes : []
    items.value = Array.isArray(itemsRes) ? itemsRes : []
  } catch (err: any) {
    error.value = err.message || 'Failed to load menu data'
  } finally {
    loading.value = false
  }
}

const selectCategory = async (catId: number | null) => {
  selectedCategoryId.value = catId
  loading.value = true
  error.value = ''
  try {
    const itemsRes: any = await menuService.getItems(catId ?? undefined)
    items.value = Array.isArray(itemsRes) ? itemsRes : []
  } catch (err: any) {
    error.value = err.message || 'Failed to filter menu items'
  } finally {
    loading.value = false
  }
}

onMounted(loadMenu)
</script>
