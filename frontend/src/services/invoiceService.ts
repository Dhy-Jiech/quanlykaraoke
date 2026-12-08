import api from './api'

export interface PaymentPayload {
  paymentMethod: 'CASH' | 'TRANSFER' | 'MOMO' | 'VNPAY' | 'ZALOPAY'
  voucherCode?: string
  redeemPoints?: number
  notes?: string
}

export const invoiceService = {
  getAll(): Promise<any[]> {
    return api.get('/invoices')
  },
  preview(bookingId: number): Promise<any> {
    return api.get(`/invoices/${bookingId}/preview`)
  },
  pay(bookingId: number, data: PaymentPayload): Promise<any> {
    return api.post(`/invoices/${bookingId}/pay`, data)
  },
  async downloadPdf(bookingId: number): Promise<void> {
    const blob: any = await api.get(`/invoices/${bookingId}/pdf`, { responseType: 'blob' })
    const url = window.URL.createObjectURL(new Blob([blob], { type: 'application/pdf' }))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `invoice_${bookingId}.pdf`)
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
  }
}

