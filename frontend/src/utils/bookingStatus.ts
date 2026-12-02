import type { BookingStatus } from '../types'

export const BOOKING_STATUS_LABELS: Record<BookingStatus, string> = {
  PENDING_PAYMENT: "⏳ To'lov kutilmoqda",
  CONFIRMED: '✅ Tasdiqlangan',
  CHECKED_IN: '📍 Check-in',
  DONE: '✂️ Bajarildi',
  CANCELLED_BY_CLIENT: '❌ Bekor qilingan',
  CANCELLED_BY_BARBER: '❌ Sartarosh bekor qildi',
  NO_SHOW: '🚫 Kelmadingiz',
}
