import { useNavigate } from 'react-router-dom'
import DirectionsButtons from '../../../components/DirectionsButtons'
import formStyles from '../../../styles/Form.module.css'
import type { Booking } from '../../../types'
import CancelSection from '../booking/CancelSection'

interface Props {
  booking: Booking
  onChange: (booking: Booking) => void
}

export function UpcomingActions({ booking, onChange }: Props) {
  const navigate = useNavigate()
  // Same rule as the backend: the time can be moved while cancelling is still free
  const canMove = booking.status === 'PENDING_PAYMENT' || booking.refundOnCancel === true

  return (
    <>
      <div className={formStyles.row}>
        {booking.status === 'CONFIRMED' && (
          <button type="button" className={formStyles.secondaryButton} onClick={() => navigate(`/bookings/${booking.id}`)}>
            🔳 QR check-in kodi
          </button>
        )}
        {booking.status === 'PENDING_PAYMENT' && (
          <button type="button" className={formStyles.secondaryButton} onClick={() => navigate(`/pay/${booking.id}`)}>
            💳 To'lash
          </button>
        )}
        {canMove && (
          <button
            type="button"
            className={formStyles.secondaryButton}
            onClick={() => navigate(`/bookings/${booking.id}/reschedule`)}
          >
            🕐 Vaqtni o'zgartirish
          </button>
        )}
      </div>
      {booking.barberLat !== null && booking.barberLng !== null && (
        <div className={formStyles.row}>
          <DirectionsButtons lat={booking.barberLat} lng={booking.barberLng} />
        </div>
      )}
      {booking.status !== 'CHECKED_IN' && <CancelSection booking={booking} onCancelled={onChange} />}
    </>
  )
}

export function PastActions({ booking }: { booking: Booking }) {
  const navigate = useNavigate()

  return (
    <div className={formStyles.row}>
      {booking.rating !== null && <span>{'⭐'.repeat(booking.rating)}</span>}
      {booking.canReview && (
        <button type="button" className={formStyles.secondaryButton} onClick={() => navigate(`/review/${booking.id}`)}>
          ⭐ Baholash
        </button>
      )}
      <button
        type="button"
        className={formStyles.secondaryButton}
        onClick={() => navigate(`/barbers/${booking.barber.id}/book`)}
      >
        🔁 Yana bron qilish
      </button>
    </div>
  )
}
