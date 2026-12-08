import api from './api'

export interface CustomerPayload {
  fullName: string
  phone: string
  email?: string | null
  birthday?: string | null
}

export const customerService = {
  search(search?: string, page = 0, size = 20): Promise<any> {
    return api.get('/customers', { params: { search: search || undefined, page, size } })
  },
  getById(id: number): Promise<any> {
    return api.get(`/customers/${id}`)
  },
  create(data: CustomerPayload): Promise<any> {
    return api.post('/customers', data)
  },
  update(id: number, data: CustomerPayload): Promise<any> {
    return api.put(`/customers/${id}`, data)
  },
  redeemPoints(id: number, points: number): Promise<number> {
    return api.post(`/customers/${id}/redeem-points`, null, { params: { points } })
  }
}

