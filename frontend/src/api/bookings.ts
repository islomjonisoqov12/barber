import type { Booking, BookingSave } from '../types'
import { api } from './client'

export const createBooking = (data: BookingSave) => api<Booking>('/bookings', 'POST', data)

export const getBooking = (id: number) => api<Booking>(`/bookings/${id}`)

export const cancelBooking = (id: number) => api<Booking>(`/bookings/${id}/cancel`, 'POST')

export const getBarberBookings = (date: string) => api<Booking[]>(`/barbers/me/bookings?date=${date}`)

export const cancelBarberBooking = (id: number) => api<Booking>(`/barbers/me/bookings/${id}/cancel`, 'POST')

export const checkIn = (code: string) => api<Booking>('/barbers/me/checkin', 'POST', { code })

export const BOOKINGS_PAGE_SIZE = 20

export const getMyBookings = (status: 'upcoming' | 'past', page: number) =>
  api<Booking[]>(`/bookings/my?status=${status}&page=${page}&size=${BOOKINGS_PAGE_SIZE}`)

export const rescheduleBooking = (id: number, startTime: string) =>
  api<Booking>(`/bookings/${id}/reschedule`, 'POST', { startTime })
