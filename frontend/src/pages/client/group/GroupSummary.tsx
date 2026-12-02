import styles from '../../../styles/Profile.module.css'
import type { GroupBooking } from '../../../types'
import { formatDate, formatTime } from '../../../utils/date'
import { formatPrice } from '../../../utils/format'

const STATUS: Record<GroupBooking['status'], string> = {
  OPEN: "⏳ To'lovlar kutilmoqda",
  FULL: "✅ Hammasi to'langan",
  CANCELLED: '❌ Bekor qilingan',
}

export default function GroupSummary({ group }: { group: GroupBooking }) {
  const first = group.seats[0]
  return (
    <>
      <h1 className={styles.name}>💍 {group.title ?? "To'y paketi"}</h1>
      <p className={styles.meta}>
        {group.barber.displayName} · {group.serviceName} · {group.seatsCount} kishi
      </p>
      <p className={styles.meta}>
        {first && `${formatDate(first.startTime)} ${formatTime(first.startTime)}`} ·{' '}
        {group.placeType === 'HOME' ? `🏠 ${group.homeAddress}` : '💈 Sartaroshxonada'}
      </p>
      <p className={styles.meta}>
        {STATUS[group.status]} · jami {formatPrice(group.totalPrice)}
      </p>
    </>
  )
}
