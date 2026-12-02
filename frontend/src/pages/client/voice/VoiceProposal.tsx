import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { createBooking } from '../../../api/bookings'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import formStyles from '../../../styles/Form.module.css'
import mapStyles from '../../../styles/MapPage.module.css'
import styles from '../../../styles/Profile.module.css'
import { useMainButton } from '../../../telegram/useMainButton'
import type { VoiceBooking } from '../../../types'
import { formatDayTime } from '../../../utils/date'
import { formatPrice } from '../../../utils/format'

// What the backend understood; nothing is booked until the client confirms a time
export default function VoiceProposal({ proposal }: { proposal: VoiceBooking }) {
  const navigate = useNavigate()
  const [time, setTime] = useState(proposal.startTime)
  const { barber } = proposal

  const { run: confirm, busy } = useAsyncAction(async () => {
    if (!barber || !proposal.serviceId || !time) return
    const booking = await createBooking({ barberId: barber.id, serviceId: proposal.serviceId, startTime: time, type: 'IN_SHOP' })
    navigate(`/pay/${booking.id}`)
  })

  useMainButton(time ? `✅ ${formatDayTime(time)} ga bron qilish` : 'Vaqtni tanlang', confirm, time !== null && !busy)

  if (!barber) {
    return (
      <section className={styles.section}>
        <h2 className={styles.sectionTitle}>Qaysi sartaroshga?</h2>
        {proposal.barberOptions?.map((option) => (
          <button key={option.id} type="button" className={formStyles.listItem} onClick={() => navigate(`/barbers/${option.id}/book`)}>
            {option.displayName}
          </button>
        ))}
      </section>
    )
  }

  const busyRequested = proposal.requestedTime !== null && proposal.startTime === null
  return (
    <section className={styles.section}>
      <h2 className={styles.sectionTitle}>{barber.displayName}</h2>
      <p className={styles.meta}>
        {proposal.serviceName} · {proposal.price !== null && formatPrice(proposal.price)}
      </p>
      {busyRequested && <p className={styles.meta}>{formatDayTime(proposal.requestedTime!)} band. Eng yaqin bo'sh vaqtlar:</p>}
      <div className={mapStyles.chips}>
        {[proposal.startTime, ...(proposal.alternatives ?? [])]
          .filter((t): t is string => t !== null)
          .map((t) => (
            <button key={t} type="button" className={t === time ? mapStyles.chipActive : mapStyles.chip} onClick={() => setTime(t)}>
              {formatDayTime(t)}
            </button>
          ))}
      </div>
      <button type="button" className={styles.linkButton} onClick={() => navigate(`/barbers/${barber.id}/book`)}>
        🕐 Boshqa vaqt
      </button>
    </section>
  )
}
