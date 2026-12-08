import api from './api'

export interface DashboardSummary {
  todayRevenue: number
  activeRooms: number
  paidInvoicesToday: number
  availableRooms: number
}

export const dashboardService = {
  getSummary(): Promise<DashboardSummary> {
    return api.get('/dashboard/summary')
  },
  getLowStockItems(): Promise<any[]> {
    return api.get('/inventory/low-stock')
  }
}

