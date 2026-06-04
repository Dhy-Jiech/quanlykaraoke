<template>
  <div class="min-h-screen bg-gray-50 text-gray-900 flex">
    <!-- Sidebar -->
    <aside class="w-64 bg-surface-card border-r border-surface-border flex flex-col hidden md:flex">
      <div class="p-6 border-b border-surface-border">
        <h2 class="text-xl font-bold text-primary">Karaoke Manager</h2>
      </div>
      <nav class="flex-1 p-4 space-y-1">
        <router-link to="/" class="flex items-center gap-3 p-3 rounded-lg hover:bg-primary-50 hover:text-primary transition-colors" active-class="bg-primary-50 text-primary font-medium">
          <i class="pi pi-home"></i>
          <span>Dashboard</span>
        </router-link>
        <router-link to="/rooms" class="flex items-center gap-3 p-3 rounded-lg hover:bg-primary-50 hover:text-primary transition-colors" active-class="bg-primary-50 text-primary font-medium">
          <i class="pi pi-box"></i>
          <span>Rooms</span>
        </router-link>
        <router-link to="/menu" class="flex items-center gap-3 p-3 rounded-lg hover:bg-primary-50 hover:text-primary transition-colors" active-class="bg-primary-50 text-primary font-medium">
          <i class="pi pi-book"></i>
          <span>Menu</span>
        </router-link>
        <router-link to="/customers" class="flex items-center gap-3 p-3 rounded-lg hover:bg-primary-50 hover:text-primary transition-colors" active-class="bg-primary-50 text-primary font-medium">
          <i class="pi pi-users"></i>
          <span>Customers</span>
        </router-link>
        <router-link to="/invoices" class="flex items-center gap-3 p-3 rounded-lg hover:bg-primary-50 hover:text-primary transition-colors" active-class="bg-primary-50 text-primary font-medium">
          <i class="pi pi-file-invoice"></i>
          <span>Invoices</span>
        </router-link>
        <router-link to="/reports" class="flex items-center gap-3 p-3 rounded-lg hover:bg-primary-50 hover:text-primary transition-colors" active-class="bg-primary-50 text-primary font-medium">
          <i class="pi pi-chart-bar"></i>
          <span>Reports</span>
        </router-link>
        <button @click="logout" class="w-full flex items-center gap-3 p-3 rounded-lg hover:bg-gray-100 text-gray-700 transition-colors mt-auto text-left">
          <i class="pi pi-sign-out text-red-500"></i>
          <span>Logout</span>
        </button>
      </nav>
    </aside>

    <!-- Main Content -->
    <main class="flex-1 flex flex-col overflow-hidden">
      <header class="h-16 bg-white border-b border-surface-border flex items-center justify-between px-6 shadow-sm z-10 transition-shadow">
        <h1 class="text-lg font-semibold lg:hidden">Menu</h1>
        <div class="hidden lg:block font-medium text-gray-600">{{ $route.name }}</div>
        <div class="flex items-center gap-4">
          <span class="text-sm font-medium text-gray-700">Hello, {{ authStore.user?.fullName }}</span>
          <div class="w-8 h-8 rounded-full bg-primary text-white flex items-center justify-center font-bold shadow-sm">
            {{ authStore.user?.fullName?.charAt(0) || 'U' }}
          </div>
        </div>
      </header>

      <div class="flex-1 overflow-hidden p-6">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const authStore = useAuthStore()
const router = useRouter()

const logout = async () => {
  await authStore.logout()
  router.push('/login')
}
</script>
