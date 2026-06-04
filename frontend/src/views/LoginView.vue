<template>
  <div class="h-screen w-full flex items-center justify-center bg-surface-ground">
    <div class="bg-surface-card p-8 shadow-md rounded-2xl w-full max-w-sm border border-surface-border">
      <div class="text-center mb-8">
        <h1 class="text-2xl font-bold text-primary mb-2">Karaoke Manager</h1>
        <p class="text-sm text-gray-500">Sign in to your account</p>
      </div>

      <div class="space-y-5">
        <div class="flex flex-col gap-2">
          <label for="username" class="text-sm font-medium">Username</label>
          <InputText id="username" v-model="username" placeholder="admin" @keyup.enter="handleLogin" />
        </div>
        
        <div class="flex flex-col gap-2">
          <label for="password" class="text-sm font-medium">Password</label>
          <Password id="password" v-model="password" :feedback="false" toggleMask @keyup.enter="handleLogin" />
        </div>

        <Message v-if="error" severity="error" :closable="false" class="text-sm">{{ error }}</Message>

        <Button 
          label="Sign In" 
          icon="pi pi-sign-in" 
          class="w-full mt-2" 
          :loading="loading" 
          @click="handleLogin" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import InputText from 'primevue/inputtext'
import Password from 'primevue/password'
import Button from 'primevue/button'
import Message from 'primevue/message'

const router = useRouter()
const authStore = useAuthStore()

const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')

const handleLogin = async () => {
  if (!username.value || !password.value) {
    error.value = 'Please enter both username and password'
    return
  }
  
  loading.value = true
  const success = await authStore.login({ username: username.value, password: password.value })
  loading.value = false
  
  if (success) {
    router.push('/')
  } else {
    error.value = authStore.error || 'Invalid credentials'
  }
}
</script>
