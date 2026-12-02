import { useNavigate } from 'react-router-dom'
import { fileUrl } from '../../../api/client'
import cardStyles from '../../../styles/BarberCard.module.css'
import styles from '../../../styles/Profile.module.css'
import type { Booking } from '../../../types'
import { BOOKING_STATUS_LABELS } from '../../../utils/bookingStatus'
import { formatPeriod } from '../../../utils/date'
import { formatPrice } from '../../../utils/format'
import { PastActions, UpcomingActions } from './BookingActions'

const UPCOMING = ['PENDING_PAYMENT', 'CONFIRMED', 'CHECKED_IN']

interface Props {
  booking: Booking
  onChange: (booking: Booking) => void
}

export default function BookingCard({ booking, onChange }: Props) {
  const navigate = useNavigate()
  const { barber } = booking

  return (
    <div className={styles.review}>
      <div className={cardStyles.card}>
        {barber.photoUrl ? (
          <img className={cardStyles.photo} src={fileUrl(barber.photoUrl)} alt="" />
        ) : (
          <span className={cardStyles.photo}>{barber.displayName[0]}</span>
        )}
        <span className={cardStyles.body}>
          <span className={cardStyles.name}>{barber.displayName}</span>
          <span className={cardStyles.meta}>
            {booking.serviceName} · {formatPeriod(booking.startTime, booking.endTime)}
          </span>
          <span className={cardStyles.meta}>
            {BOOKING_STATUS_LABELS[booking.status]} · depozit {formatPrice(booking.depositAmount)}
          </span>
        </span>
      </div>
      {UPCOMING.includes(booking.status) ? (
        <UpcomingActions booking={booking} onChange={onChange} />
      ) : (
        <PastActions booking={booking} />
      )}
      <button type="button" className={styles.linkButton} onClick={() => navigate(`/bookings/${booking.id}`)}>
        Batafsil
      </button>
    </div>
  )
}
