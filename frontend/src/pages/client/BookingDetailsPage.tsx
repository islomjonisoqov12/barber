import { QRCodeSVG } from 'qrcode.react'
import { useCallback, useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { getBooking } from '../../api/bookings'
import EmptyState from '../../components/EmptyState'
import styles from '../../styles/Booking.module.css'
import profileStyles from '../../styles/Profile.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import type { Booking } from '../../types'
import { BOOKING_STATUS_LABELS } from '../../utils/bookingStatus'
import { formatPeriod } from '../../utils/date'
import { formatPrice } from '../../utils/format'
import CancelSection from './booking/CancelSection'

export default function BookingDetailsPage() {
  const id = Number(useParams().id)
  const navigate = useNavigate()
  const [booking, setBooking] = useState<Booking | null>(null)
  useBackButton(useCallback(() => navigate('/'), [navigate]))

  useEffect(() => {
    getBooking(id)
      .then(setBooking)
      .catch(() => undefined)
  }, [id])

  if (!booking) return <EmptyState text="Yuklanmoqda..." />

  return (
    <div className={profileStyles.root}>
      <h1 className={profileStyles.name}>{booking.barber.displayName}</h1>
      <p className={profileStyles.queueText}>{BOOKING_STATUS_LABELS[booking.status]}</p>
      <div className={styles.summary}>
        <Row label="Xizmat" value={booking.serviceName} />
        <Row label="Vaqt" value={formatPeriod(booking.startTime, booking.endTime)} />
        <Row label="Joy" value={booking.type === 'HOME' ? `🏠 ${booking.homeAddress}` : 'Sartaroshxonada'} />
        <Row label="Jami narx" value={formatPrice(booking.totalPrice)} />
        <Row label="Depozit" value={formatPrice(booking.depositAmount)} />
      </div>
      {booking.status === 'CONFIRMED' && (
        <div className={profileStyles.qr}>
          <QRCodeSVG value={booking.checkinCode} size={200} />
          <span>Kelganingizda sartaroshga ko'rsating</span>
        </div>
      )}
      {booking.status === 'PENDING_PAYMENT' && (
        <button type="button" className={profileStyles.primaryButton} onClick={() => navigate(`/pay/${id}`)}>
          To'lovga o'tish
        </button>
      )}
      {booking.status === 'DONE' && !booking.reviewId && (
        <button type="button" className={profileStyles.primaryButton} onClick={() => navigate(`/review/${id}`)}>
          ⭐ Sharh yozish
        </button>
      )}
      {(booking.status === 'PENDING_PAYMENT' || booking.status === 'CONFIRMED') && (
        <CancelSection booking={booking} onCancelled={setBooking} />
      )}
    </div>
  )
}

function Row({ label, value }: { label: string; value: string }) {
  return (
    <div className={styles.summaryRow}>
      <span className={profileStyles.meta}>{label}</span>
      <span>{value}</span>
    </div>
  )
}
