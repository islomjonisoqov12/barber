import type { AdminStats, BarberStats, Booking, BookingStatus, Paged, RebookSuggestion } from '../types'
import { api } from './client'

export const ADMIN_PAGE_SIZE = 20

export const getBarberStats = (from: string, to: string) =>
  api<BarberStats>(`/barbers/me/stats?from=${from}&to=${to}`)

export const getAdminStats = (from: string, to: string) => api<AdminStats>(`/admin/stats?from=${from}&to=${to}`)

export interface AdminBookingFilter {
  status?: BookingStatus
  from?: string
  to?: string
}

export function searchBookings(filter: AdminBookingFilter, page: number) {
  const params = new URLSearchParams({ page: String(page), size: String(ADMIN_PAGE_SIZE) })
  for (const [key, value] of Object.entries(filter)) {
    if (value) params.set(key, value)
  }
  return api<Paged<Booking>>(`/admin/bookings?${params}`)
}

export const runPrediction = (clientId: number) =>
  api<RebookSuggestion>(`/admin/predictions/run-now?clientId=${clientId}`, 'POST')
