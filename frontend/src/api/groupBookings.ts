import type { Booking, GroupBooking, GroupBookingSave, PaymentProvider } from '../types'
import { api } from './client'

export const createGroupBooking = (data: GroupBookingSave) => api<GroupBooking>('/group-bookings', 'POST', data)

export const getGroupBooking = (id: number) => api<GroupBooking>(`/group-bookings/${id}`)

export const payAllSeats = (id: number, provider: PaymentProvider) =>
  api<GroupBooking>(`/group-bookings/${id}/pay-all?provider=${provider}`, 'POST')

export const getGroupInvite = (code: string) => api<GroupBooking>(`/group-bookings/invite/${code}`)

export const takeSeat = (code: string, seatId: number) =>
  api<Booking>(`/group-bookings/invite/${code}/seats/${seatId}`, 'POST')
