import { fileUrl } from '../api/client'
import styles from '../styles/BarberCard.module.css'
import type { NearbyBarber } from '../types'
import { formatDistance, formatQueue, formatRating } from '../utils/format'

export default function BarberCard({ barber, onClick }: { barber: NearbyBarber; onClick: () => void }) {
  return (
    <button type="button" className={styles.card} onClick={onClick}>
      {barber.photoUrl ? (
        <img className={styles.photo} src={fileUrl(barber.photoUrl)} alt="" />
      ) : (
        <span className={styles.photo}>{barber.displayName[0]}</span>
      )}
      <span className={styles.body}>
        <span className={styles.name}>
          {barber.displayName} {barber.openNow && <span className={styles.open}>● ochiq</span>}
        </span>
        <span className={styles.meta}>
          {formatRating(barber)} · {formatDistance(barber.distanceKm)}
        </span>
        <span className={styles.meta}>{formatQueue(barber)}</span>
        {barber.nextFreeSlot && <span className={styles.meta}>🕒 Bugun bo'sh: {barber.nextFreeSlot}</span>}
      </span>
    </button>
  )
}
