import axios from 'axios'
import { useAuthStore } from '../stores/auth'

const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json'
  }
})

// Request interceptor to attach JWT token
api.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore()
    if (authStore.accessToken) {
      config.headers.Authorization = `Bearer ${authStore.accessToken}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// Response interceptor to handle token refresh
api.interceptors.response.use(
  (response) => (response.data && 'data' in response.data ? response.data.data : response.data),
  async (error) => {
    const originalRequest = error.config
    
    // Auto-refresh mechanism (401 Unauthorized, not a retry)
    if (error.response?.status === 401 && !originalRequest._retry && originalRequest.url !== '/auth/login') {
      originalRequest._retry = true
      
      const authStore = useAuthStore()
      if (authStore.refreshToken) {
        try {
            await authStore.performTokenRefresh()
            // Retry request with new token
            originalRequest.headers.Authorization = `Bearer ${authStore.accessToken}`
            return api(originalRequest)
        } catch (e) {
            authStore.logout()
            window.location.href = '/login'
        }
      } else {
        authStore.logout()
        window.location.href = '/login'
      }
    }
    
    // Extract standard backend error message if exists
    const backendMessage = error.response?.data?.message
    if (backendMessage) {
        error.message = backendMessage
    }
    
    return Promise.reject(error)
  }
)

export default api
