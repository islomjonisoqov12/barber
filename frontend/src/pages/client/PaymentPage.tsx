import { QRCodeSVG } from 'qrcode.react'
import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { getBooking } from '../../api/bookings'
import { demoPay } from '../../api/payments'
import EmptyState from '../../components/EmptyState'
import styles from '../../styles/Payment.module.css'
import { useBackButton } from '../../telegram/useBackButton'
import { webApp } from '../../telegram/webApp'
import type { Booking, PaymentProvider } from '../../types'
import { formatDayTime } from '../../utils/date'
import { formatPrice } from '../../utils/format'

const PROCESSING_MS = 1500

type Phase = 'choose' | 'processing' | 'paid'

export default function PaymentPage() {
  const bookingId = Number(useParams().bookingId)
  const navigate = useNavigate()
  const [booking, setBooking] = useState<Booking | null>(null)
  const [phase, setPhase] = useState<Phase>('choose')
  useBackButton()

  useEffect(() => {
    getBooking(bookingId)
      .then(setBooking)
      .catch(() => undefined)
  }, [bookingId])

  const pay = async (provider: PaymentProvider) => {
    setPhase('processing')
    await new Promise((resolve) => setTimeout(resolve, PROCESSING_MS))
    try {
      setBooking(await demoPay(bookingId, provider))
      setPhase('paid')
      webApp?.HapticFeedback?.notificationOccurred('success')
    } catch {
      setPhase('choose')
    }
  }

  if (!booking) return <EmptyState text="Yuklanmoqda..." />

  const openBooking = () => navigate(`/bookings/${bookingId}`, { replace: true })

  if (phase === 'paid') {
    return (
      <div className={styles.root}>
        <p className={styles.success}>✅ To'lov o'tdi! Broningiz tasdiqlandi</p>
        <button type="button" className={styles.openBooking} onClick={openBooking}>
          Bronni ko'rish
        </button>
      </div>
    )
  }
  if (booking.status !== 'PENDING_PAYMENT') {
    return <EmptyState text="Bu bron uchun to'lov kutilmayapti" />
  }

  return (
    <div className={styles.root}>
      <p className={styles.label}>
        {booking.barber.displayName} · {booking.serviceName} · {formatDayTime(booking.startTime)}
      </p>
      <p className={styles.amount}>{formatPrice(booking.depositAmount)}</p>
      <p className={styles.label}>Depozit — jami {formatPrice(booking.totalPrice)} dan</p>
      {phase === 'processing' ? (
        <p className={styles.processing}>To'lov amalga oshirilmoqda...</p>
      ) : (
        <div className={styles.providers}>
          <button type="button" className={styles.click} onClick={() => pay('CLICK')}>
            Click
          </button>
          <button type="button" className={styles.payme} onClick={() => pay('PAYME')}>
            Payme
          </button>
        </div>
      )}
      {booking.paymentUrl && (
        <div className={styles.qr}>
          <QRCodeSVG value={booking.paymentUrl} size={160} />
          <span className={styles.label}>Boshqa telefon bilan skanerlab to'lash</span>
        </div>
      )}
      <p className={styles.demo}>Demo rejim — haqiqiy pul yechilmaydi</p>
    </div>
  )
}
