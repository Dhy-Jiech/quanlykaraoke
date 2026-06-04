<template>
  <div class="h-full flex flex-col">
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
       <div class="bg-white p-6 rounded-xl shadow-sm border border-surface-border flex justify-between items-center bg-gradient-to-br from-white to-gray-50 hover:shadow-md transition-shadow">
         <div>
           <p class="text-sm text-gray-500 font-medium mb-1">Today's Revenue</p>
           <h3 class="text-3xl font-bold text-gray-800">5,432,000 ₫</h3>
         </div>
         <div class="w-12 h-12 rounded-full bg-green-100 text-green-600 flex justify-center items-center shadow-inner">
           <i class="pi pi-wallet text-xl"></i>
         </div>
       </div>
       
       <div class="bg-white p-6 rounded-xl shadow-sm border border-surface-border flex justify-between items-center bg-gradient-to-br from-white to-gray-50 hover:shadow-md transition-shadow">
         <div>
           <p class="text-sm text-gray-500 font-medium mb-1">Active Rooms</p>
           <h3 class="text-3xl font-bold text-gray-800">4 / 12</h3>
         </div>
         <div class="w-12 h-12 rounded-full bg-blue-100 text-blue-600 flex justify-center items-center shadow-inner">
           <i class="pi pi-users text-xl"></i>
         </div>
       </div>
       
       <div class="bg-white p-6 rounded-xl shadow-sm border border-surface-border flex justify-between items-center bg-gradient-to-br from-white to-gray-50 hover:shadow-md transition-shadow">
         <div>
           <p class="text-sm text-gray-500 font-medium mb-1">Stock Alerts</p>
           <h3 class="text-3xl font-bold text-gray-800">2 Items</h3>
         </div>
         <div class="w-12 h-12 rounded-full bg-orange-100 text-orange-600 flex justify-center items-center shadow-inner">
           <i class="pi pi-bell text-xl"></i>
         </div>
       </div>
    </div>
    
    <div class="bg-white rounded-xl shadow-sm border border-surface-border p-6 flex-1 flex flex-col justify-center items-center text-center">
      <div class="w-24 h-24 bg-primary-50 rounded-full flex items-center justify-center mb-4">
        <i class="pi pi-chart-pie text-4xl text-primary"></i>
      </div>
      <h2 class="text-xl font-bold text-gray-800 mb-2">Welcome to Karaoke Manager</h2>
      <p class="text-gray-500 max-w-md">Your dashboard overview is ready. Navigate through the sidebar to manage rooms, orders, and business reports.</p>
    </div>
  </div>
</template>

<script setup lang="ts">
// Dashboard logic placeholder
</script>
