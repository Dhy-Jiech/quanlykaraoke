<template>
  <div class="h-full flex flex-col overflow-hidden">
    <div class="flex flex-wrap justify-between items-center gap-3 mb-5">
      <div>
        <h2 class="text-2xl font-bold text-gray-800">Customers</h2>
        <p class="text-sm text-gray-500">Total: {{ totalElements }} customers</p>
      </div>
      <div class="flex gap-2 items-center">
        <InputText v-model="searchQuery" placeholder="Search name or phone..." size="small" @keyup.enter="fetchCustomers(0)" />
        <Button icon="pi pi-search" outlined size="small" @click="fetchCustomers(0)" />
        <Button label="Add Customer" icon="pi pi-plus" size="small" @click="openCreateDialog" />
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
            <th class="py-3 px-4">Customer</th>
            <th class="py-3 px-4">Phone</th>
            <th class="py-3 px-4">Tier</th>
            <th class="py-3 px-4 text-right">Points</th>
            <th class="py-3 px-4 text-right">Total Spent</th>
            <th class="py-3 px-4 text-center">Actions</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-100 text-sm">
          <tr v-if="customers.length === 0">
            <td colspan="6" class="py-12 text-center text-gray-400">No customers found.</td>
          </tr>
          <tr v-for="c in customers" :key="c.id" class="hover:bg-gray-50/70">
            <td class="py-3 px-4">
              <p class="font-semibold text-gray-800">{{ c.fullName }}</p>
              <p v-if="c.email" class="text-xs text-gray-400">{{ c.email }}</p>
            </td>
            <td class="py-3 px-4 text-gray-700">{{ c.phone }}</td>
            <td class="py-3 px-4">
              <Badge :value="c.membershipTier" :severity="tierSeverity(c.membershipTier)" />
            </td>
            <td class="py-3 px-4 text-right font-semibold text-primary">{{ c.loyaltyPoints }}</td>
            <td class="py-3 px-4 text-right font-medium text-gray-800">{{ formatCurrency(c.totalSpent) }}</td>
            <td class="py-3 px-4 text-center">
              <div class="flex justify-center gap-1">
                <Button icon="pi pi-pencil" text rounded size="small" @click="openEditDialog(c)" />
                <Button icon="pi pi-gift" text rounded severity="success" size="small" :disabled="!c.loyaltyPoints" @click="openRedeemDialog(c)" />
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Pagination -->
    <div v-if="totalPages > 1" class="flex justify-end items-center gap-2 mt-4">
      <Button icon="pi pi-chevron-left" outlined size="small" :disabled="page <= 0" @click="fetchCustomers(page - 1)" />
      <span class="text-sm text-gray-600">Page {{ page + 1 }} / {{ totalPages }}</span>
      <Button icon="pi pi-chevron-right" outlined size="small" :disabled="page >= totalPages - 1" @click="fetchCustomers(page + 1)" />
    </div>

    <!-- Create / Edit Dialog -->
    <Dialog v-model:visible="formDialogVisible" :header="editingId ? 'Edit Customer' : 'Add Customer'" modal class="w-full max-w-md">
      <div class="space-y-4 pt-2">
        <div class="flex flex-col gap-1.5">
          <label class="text-sm font-medium text-gray-700">Full Name *</label>
          <InputText v-model="form.fullName" placeholder="Nguyễn Văn A" class="w-full" />
        </div>
        <div class="flex flex-col gap-1.5">
          <label class="text-sm font-medium text-gray-700">Phone (9-11 digits) *</label>
          <InputText v-model="form.phone" placeholder="0901234567" class="w-full" />
        </div>
        <div class="flex flex-col gap-1.5">
          <label class="text-sm font-medium text-gray-700">Email</label>
          <InputText v-model="form.email" placeholder="email@example.com" class="w-full" />
        </div>
        <div class="flex flex-col gap-1.5">
          <label class="text-sm font-medium text-gray-700">Birthday (YYYY-MM-DD)</label>
          <InputText v-model="form.birthday" type="date" class="w-full" />
        </div>
      </div>
      <template #footer>
        <Button label="Cancel" text severity="secondary" @click="formDialogVisible = false" />
        <Button :label="editingId ? 'Save Changes' : 'Create'" icon="pi pi-check" :loading="saving" @click="saveCustomer" />
      </template>
    </Dialog>

    <!-- Redeem Points Dialog -->
    <Dialog v-model:visible="redeemDialogVisible" header="Redeem Loyalty Points" modal class="w-full max-w-sm">
      <div v-if="selectedCustomer" class="space-y-4 pt-2">
        <p class="text-sm text-gray-600">
          Customer: <strong>{{ selectedCustomer.fullName }}</strong><br />
          Available Points: <strong class="text-primary">{{ selectedCustomer.loyaltyPoints }}</strong>
        </p>
        <div class="flex flex-col gap-1.5">
          <label class="text-sm font-medium text-gray-700">Points to Redeem</label>
          <InputNumber v-model="redeemPointsValue" :min="1" :max="selectedCustomer.loyaltyPoints" class="w-full" />
        </div>
      </div>
      <template #footer>
        <Button label="Cancel" text severity="secondary" @click="redeemDialogVisible = false" />
        <Button label="Redeem" icon="pi pi-gift" severity="success" :loading="saving" @click="submitRedeem" />
      </template>
    </Dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import Badge from 'primevue/badge'
import Dialog from 'primevue/dialog'
import { customerService } from '../services/customerService'
import { formatCurrency } from '../utils/formatters'

const loading = ref(false)
const saving = ref(false)
const error = ref('')
const customers = ref<any[]>([])
const searchQuery = ref('')
const page = ref(0)
const size = 20
const totalElements = ref(0)
const totalPages = ref(0)

const formDialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = ref({
  fullName: '',
  phone: '',
  email: '',
  birthday: ''
})

const redeemDialogVisible = ref(false)
const selectedCustomer = ref<any>(null)
const redeemPointsValue = ref(10)

const tierSeverity = (tier: string) => {
  switch (tier) {
    case 'DIAMOND': return 'info'
    case 'GOLD': return 'warning'
    case 'SILVER': return 'secondary'
    default: return 'contrast'
  }
}

const fetchCustomers = async (targetPage = 0) => {
  loading.value = true
  error.value = ''
  page.value = targetPage
  try {
    const res: any = await customerService.search(searchQuery.value.trim(), targetPage, size)
    customers.value = res?.content || []
    totalElements.value = res?.totalElements || 0
    totalPages.value = res?.totalPages || 0
  } catch (err: any) {
    error.value = err.message || 'Failed to load customers'
  } finally {
    loading.value = false
  }
}

const openCreateDialog = () => {
  editingId.value = null
  form.value = { fullName: '', phone: '', email: '', birthday: '' }
  formDialogVisible.value = true
}

const openEditDialog = (c: any) => {
  editingId.value = c.id
  form.value = {
    fullName: c.fullName || '',
    phone: c.phone || '',
    email: c.email || '',
    birthday: c.birthday || ''
  }
  formDialogVisible.value = true
}

const saveCustomer = async () => {
  saving.value = true
  error.value = ''
  try {
    const payload = {
      fullName: form.value.fullName.trim(),
      phone: form.value.phone.trim(),
      email: form.value.email?.trim() || null,
      birthday: form.value.birthday || null
    }
    if (editingId.value) {
      await customerService.update(editingId.value, payload)
    } else {
      await customerService.create(payload)
    }
    formDialogVisible.value = false
    await fetchCustomers(page.value)
  } catch (err: any) {
    error.value = err.message || 'Failed to save customer'
  } finally {
    saving.value = false
  }
}

const openRedeemDialog = (c: any) => {
  selectedCustomer.value = c
  redeemPointsValue.value = Math.min(10, c.loyaltyPoints || 1)
  redeemDialogVisible.value = true
}

const submitRedeem = async () => {
  if (!selectedCustomer.value) return
  saving.value = true
  error.value = ''
  try {
    await customerService.redeemPoints(selectedCustomer.value.id, redeemPointsValue.value)
    redeemDialogVisible.value = false
    await fetchCustomers(page.value)
  } catch (err: any) {
    error.value = err.message || 'Failed to redeem points'
  } finally {
    saving.value = false
  }
}

onMounted(() => fetchCustomers(0))
</script>
