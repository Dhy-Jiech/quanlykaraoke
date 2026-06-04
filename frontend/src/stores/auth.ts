import { defineStore } from 'pinia'
import { authService } from '../services/authService'
import axios from 'axios'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    accessToken: localStorage.getItem('access_token') || null,
    refreshToken: localStorage.getItem('refresh_token') || null,
    user: JSON.parse(localStorage.getItem('user_info') || 'null'),
    loading: false,
    error: null as string | null
  }),
  
  getters: {
    isAuthenticated: (state) => !!state.accessToken,
    isAdmin: (state) => state.user?.role === 'ADMIN'
  },
  
  actions: {
    async login(credentials: any) {
      this.loading = true
      this.error = null
      try {
        const response: any = await authService.login(credentials)
        this.setAuthData(response)
        return true
      } catch (err: any) {
        this.error = err.message || 'Login failed'
        return false
      } finally {
        this.loading = false
      }
    },
    
    async logout() {
      try {
        if (this.accessToken) {
          await authService.logout()
        }
      } catch (e) {
        console.warn('Logout API failed, ignoring...')
      } finally {
        this.clearAuthData()
      }
    },
    
    async performTokenRefresh() {
      if (!this.refreshToken) throw new Error('No refresh token available')
      
      try {
        const res = await axios.post('/api/auth/refresh', { refreshToken: this.refreshToken })
        const data = res.data.data
        this.setAuthData(data)
        return data.accessToken
      } catch (err) {
        this.clearAuthData()
        throw err
      }
    },
    
    setAuthData(data: any) {
      this.accessToken = data.accessToken
      this.refreshToken = data.refreshToken
      this.user = data.staff
      
      localStorage.setItem('access_token', data.accessToken)
      localStorage.setItem('refresh_token', data.refreshToken)
      localStorage.setItem('user_info', JSON.stringify(data.staff))
    },
    
    clearAuthData() {
      this.accessToken = null
      this.refreshToken = null
      this.user = null
      
      localStorage.removeItem('access_token')
      localStorage.removeItem('refresh_token')
      localStorage.removeItem('user_info')
    }
  }
})
