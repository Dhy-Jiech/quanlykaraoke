import api from './api'

export const reportService = {
  getRevenue(from: string, to: string): Promise<number> {
    return api.get('/reports/revenue', { params: { from, to } })
  },
  getTopSellingItems(from: string, to: string, limit = 10): Promise<any> {
    return api.get('/reports/menu/top-selling', { params: { from, to, limit } })
  },
  getTopCustomers(limit = 10): Promise<any> {
    return api.get('/reports/customers/top', { params: { limit } })
  }
}

