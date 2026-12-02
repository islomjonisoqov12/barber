import { useEffect, useState } from 'react'
import { type AdminBookingFilter, searchBookings } from '../../api/stats'
import formStyles from '../../styles/Form.module.css'
import styles from '../../styles/Stats.module.css'
import type { Booking, BookingStatus, Paged } from '../../types'
import { formatDayTime } from '../../utils/date'
import { formatPrice } from '../../utils/format'

const STATUSES: BookingStatus[] = [
  'PENDING_PAYMENT', 'CONFIRMED', 'CHECKED_IN', 'DONE', 'CANCELLED_BY_CLIENT', 'CANCELLED_BY_BARBER', 'NO_SHOW',
]

export default function BookingsTable() {
  const [filter, setFilter] = useState<AdminBookingFilter>({})
  const [page, setPage] = useState(0)
  const [result, setResult] = useState<Paged<Booking> | null>(null)

  useEffect(() => {
    searchBookings(filter, page)
      .then(setResult)
      .catch(() => undefined)
  }, [filter, page])

  const changeFilter = (patch: AdminBookingFilter) => {
    setFilter((current) => ({ ...current, ...patch }))
    setPage(0)
  }

  return (
    <section className={styles.chart}>
      <h2 className={styles.chartTitle}>Kim kimga yozilgan</h2>
      <div className={styles.filters}>
        <select
          value={filter.status ?? ''}
          onChange={(e) => changeFilter({ status: (e.target.value || undefined) as BookingStatus | undefined })}
        >
          <option value="">Barcha holatlar</option>
          {STATUSES.map((status) => (
            <option key={status} value={status}>{status}</option>
          ))}
        </select>
        <input type="date" aria-label="Qachondan" value={filter.from ?? ''} onChange={(e) => changeFilter({ from: e.target.value })} />
        <input type="date" aria-label="Qachongacha" value={filter.to ?? ''} onChange={(e) => changeFilter({ to: e.target.value })} />
      </div>
      <table className={styles.table}>
        <thead>
          <tr>
            <th>Vaqt</th>
            <th>Mijoz → Sartarosh</th>
            <th>Holat</th>
          </tr>
        </thead>
        <tbody>
          {result?.content.map((booking) => (
            <tr key={booking.id}>
              <td>{formatDayTime(booking.startTime)}</td>
              <td>
                {booking.client.firstName} → {booking.barber.displayName}
                <br />
                <small className={formStyles.hint}>{booking.serviceName} · {formatPrice(booking.totalPrice)}</small>
              </td>
              <td>{booking.status}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {result && result.content.length === 0 && <p className={formStyles.hint}>Bron topilmadi</p>}
      {result && result.page.totalPages > 1 && (
        <div className={styles.pager}>
          <button type="button" className={formStyles.secondaryButton} disabled={page === 0} onClick={() => setPage(page - 1)}>
            ← Oldingi
          </button>
          <span className={formStyles.hint}>{page + 1} / {result.page.totalPages}</span>
          <button
            type="button"
            className={formStyles.secondaryButton}
            disabled={page + 1 >= result.page.totalPages}
            onClick={() => setPage(page + 1)}
          >
            Keyingi →
          </button>
        </div>
      )}
    </section>
  )
}
