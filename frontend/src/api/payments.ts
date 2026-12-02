import type { Booking, PaymentProvider } from '../types'
import { api } from './client'

export const demoPay = (bookingId: number, provider: PaymentProvider) =>
  api<Booking>(`/payments/${bookingId}/demo-pay?provider=${provider}`, 'POST')
