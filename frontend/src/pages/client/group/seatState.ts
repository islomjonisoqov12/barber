import type { Booking, GroupBooking } from '../../../types'

export type SeatState = 'free' | 'waiting' | 'paid' | 'closed'

// A seat still in the organizer's name is free to take, even when the organizer already paid it
export function seatState(seat: Booking, group: GroupBooking): SeatState {
  if (!['PENDING_PAYMENT', 'CONFIRMED', 'CHECKED_IN', 'DONE'].includes(seat.status)) return 'closed'
  if (seat.client.id === group.organizer.id) return 'free'
  return seat.status === 'PENDING_PAYMENT' ? 'waiting' : 'paid'
}

export const SEAT_LABELS: Record<SeatState, string> = {
  free: "🪑 Bo'sh",
  waiting: "⏳ To'lov kutilmoqda",
  paid: "✅ To'landi",
  closed: '❌ Bekor qilingan',
}
