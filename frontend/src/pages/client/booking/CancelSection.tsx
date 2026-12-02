import { cancelBooking } from '../../../api/bookings'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import formStyles from '../../../styles/Form.module.css'
import styles from '../../../styles/Profile.module.css'
import { confirm } from '../../../telegram/webApp'
import type { Booking } from '../../../types'
import { formatPrice } from '../../../utils/format'

export default function CancelSection({ booking, onCancelled }: { booking: Booking; onCancelled: (b: Booking) => void }) {
  const warning = cancelWarning(booking)

  const { run: cancel, busy } = useAsyncAction(async () => {
    if (await confirm(`${warning}\n\nBronni bekor qilasizmi?`)) {
      onCancelled(await cancelBooking(booking.id))
    }
  })

  return (
    <>
      <p className={booking.refundOnCancel === false && booking.status === 'CONFIRMED' ? styles.dayOffBanner : styles.meta}>
        {warning}
      </p>
      <button type="button" className={formStyles.secondaryButton} disabled={busy} onClick={cancel}>
        Bronni bekor qilish
      </button>
    </>
  )
}

function cancelWarning(booking: Booking): string {
  if (booking.status === 'PENDING_PAYMENT') return "To'lov hali qilinmagan, bekor qilish bepul"
  return booking.refundOnCancel
    ? "Pul to'liq qaytariladi (boshlanishiga 3 soatdan ko'p vaqt bor)"
    : `Hozir bekor qilsangiz, ${formatPrice(booking.depositAmount)} qaytmaydi (3 soatdan kam qoldi)`
}
