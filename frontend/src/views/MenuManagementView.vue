<template>
  <div class="h-full flex flex-col">
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-2xl font-bold text-gray-800">Menu Management</h2>
      <Button label="Add Item" icon="pi pi-plus" />
    </div>
    
    <div class="bg-white rounded-xl shadow-sm border border-surface-border p-6 flex-1 flex flex-col justify-center items-center">
       <i class="pi pi-book text-6xl text-gray-300 mb-4"></i>
       <h3 class="text-lg font-semibold text-gray-600">Menu Module</h3>
       <p class="text-sm text-gray-400 max-w-md text-center mt-2">Manage your food and beverage catalog here. This view will include categories, availability toggles, and stock editing.</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import Button from 'primevue/button'
</script>
