import { useCallback, useEffect, useState } from 'react'
import { cancelBarberBooking, getBarberBookings } from '../../../api/bookings'
import styles from '../../../styles/Form.module.css'
import { confirm } from '../../../telegram/webApp'
import type { Booking } from '../../../types'
import { formatTime, isoDate } from '../../../utils/date'

const ACTIVE = ['PENDING_PAYMENT', 'CONFIRMED', 'CHECKED_IN']
const STATUS_LABELS: Partial<Record<Booking['status'], string>> = {
  PENDING_PAYMENT: "to'lov kutilmoqda",
  CONFIRMED: 'tasdiqlangan',
  CHECKED_IN: 'keldi',
}

// refreshKey changes when the panel knows bookings changed (e.g. after a check-in)
export default function TodayBookings({ refreshKey }: { refreshKey: number }) {
  const [bookings, setBookings] = useState<Booking[]>([])

  const load = useCallback(() => {
    getBarberBookings(isoDate())
      .then((list) => setBookings(list.filter((b) => ACTIVE.includes(b.status))))
      .catch(() => undefined)
  }, [])

  useEffect(load, [load, refreshKey])

  const cancel = async (booking: Booking) => {
    if (!(await confirm(`${booking.client.firstName} bronini bekor qilasizmi? Depozit mijozga qaytariladi.`))) return
    await cancelBarberBooking(booking.id).catch(() => undefined)
    load()
  }

  if (bookings.length === 0) return <p className={styles.hint}>Bugun bron yo'q</p>
  return (
    <ul className={styles.list}>
      {bookings.map((booking) => (
        <li key={booking.id} className={styles.listItem}>
          <span>
            {formatTime(booking.startTime)} · {booking.client.firstName} · {booking.serviceName}
            {booking.type === 'HOME' && ' · 🏠'}
            <br />
            <small className={styles.hint}>{STATUS_LABELS[booking.status]}</small>
          </span>
          {booking.status !== 'CHECKED_IN' && (
            <button type="button" className={styles.remove} onClick={() => cancel(booking)} aria-label="Bekor qilish">
              ✕
            </button>
          )}
        </li>
      ))}
    </ul>
  )
}
