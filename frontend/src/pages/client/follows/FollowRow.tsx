import { useNavigate } from 'react-router-dom'
import { fileUrl } from '../../../api/client'
import { setFollowNotify, unfollow } from '../../../api/follows'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import cardStyles from '../../../styles/BarberCard.module.css'
import formStyles from '../../../styles/Form.module.css'
import styles from '../../../styles/Profile.module.css'
import { confirm } from '../../../telegram/webApp'
import type { BarberStatus, FollowedBarber } from '../../../types'
import { formatDistance, formatRating } from '../../../utils/format'

const STATUS_LABELS: Record<BarberStatus, string> = {
  OPEN: '🟢 Ochiq',
  CLOSED: '⚪ Yopiq',
  DAY_OFF: '🚫 Bugun dam olmoqda',
}

interface Props {
  barber: FollowedBarber
  onChange: (barber: FollowedBarber) => void
  onUnfollowed: (id: number) => void
}

export default function FollowRow({ barber, onChange, onUnfollowed }: Props) {
  const navigate = useNavigate()
  const distance = barber.distanceKm === null ? '' : ` · ${formatDistance(barber.distanceKm)}`

  const { run: toggleNotify, busy } = useAsyncAction(async () => {
    await setFollowNotify(barber.id, !barber.notify)
    onChange({ ...barber, notify: !barber.notify })
  })

  const { run: remove } = useAsyncAction(async () => {
    if (!(await confirm(`${barber.displayName} obunasini bekor qilasizmi?`))) return
    await unfollow(barber.id)
    onUnfollowed(barber.id)
  })

  return (
    <div className={styles.review}>
      <button type="button" className={cardStyles.card} onClick={() => navigate(`/barbers/${barber.id}`)}>
        {barber.photoUrl ? (
          <img className={cardStyles.photo} src={fileUrl(barber.photoUrl)} alt="" />
        ) : (
          <span className={cardStyles.photo}>{barber.displayName[0]}</span>
        )}
        <span className={cardStyles.body}>
          <span className={cardStyles.name}>{barber.displayName}</span>
          <span className={cardStyles.meta}>
            {formatRating(barber)}
            {distance} · {STATUS_LABELS[barber.status]}
          </span>
          <span className={cardStyles.meta}>
            {barber.queueCount === 0 ? "👥 Navbat yo'q" : `👥 Navbatda ${barber.queueCount} kishi`}
          </span>
        </span>
      </button>
      {barber.lastAnnouncement && <p className={styles.reviewText}>📢 {barber.lastAnnouncement}</p>}
      <div className={formStyles.row}>
        <button type="button" className={formStyles.secondaryButton} onClick={() => navigate(`/barbers/${barber.id}/book`)}>
          📅 Bron qilish
        </button>
        <button
          type="button"
          className={formStyles.secondaryButton}
          disabled={busy}
          onClick={toggleNotify}
          aria-label={barber.notify ? "Bildirishnomani o'chirish" : 'Bildirishnomani yoqish'}
        >
          {barber.notify ? '🔔' : '🔕'}
        </button>
        <button type="button" className={formStyles.secondaryButton} onClick={remove}>
          Obunani bekor qilish
        </button>
      </div>
    </div>
  )
}
