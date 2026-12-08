import axios from 'axios'
import api from './api'

export const authService = {
  login(data: any) {
    return api.post('/auth/login', data)
  },
  refresh(refreshToken: string) {
    return axios.post('/api/auth/refresh', { refreshToken }) // Using raw axios here to avoid 401 interceptor loops
  },
  logout() {
    return api.post('/auth/logout')
  }
}
