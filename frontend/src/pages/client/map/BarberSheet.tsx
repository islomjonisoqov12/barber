import { useNavigate } from 'react-router-dom'
import { fileUrl } from '../../../api/client'
import BottomSheet from '../../../components/BottomSheet'
import DirectionsButtons from '../../../components/DirectionsButtons'
import formStyles from '../../../styles/Form.module.css'
import styles from '../../../styles/MapPage.module.css'
import { useMainButton } from '../../../telegram/useMainButton'
import type { NearbyBarber } from '../../../types'
import { formatDistance, formatQueue, formatRating } from '../../../utils/format'

export default function BarberSheet({ barber, onClose }: { barber: NearbyBarber; onClose: () => void }) {
  const navigate = useNavigate()
  const openProfile = () => navigate(`/barbers/${barber.id}`)
  const book = (time?: string) => navigate(`/barbers/${barber.id}/book${time ? `?time=${time}` : ''}`)

  useMainButton('📅 Bron qilish', () => book())

  return (
    <BottomSheet onClose={onClose} onExpand={openProfile}>
      <div className={styles.sheetHeader}>
        {barber.photoUrl ? (
          <img className={styles.sheetPhoto} src={fileUrl(barber.photoUrl)} alt="" />
        ) : (
          <span className={styles.sheetPhoto}>{barber.displayName[0]}</span>
        )}
        <div>
          <h2 className={styles.sheetName}>{barber.displayName}</h2>
          <p className={styles.sheetMeta}>
            {formatRating(barber)} · {formatDistance(barber.distanceKm)} · {barber.openNow ? 'Ochiq' : 'Yopiq'}
            {barber.live && <span className={styles.liveTag}> · ● LIVE</span>}
          </p>
        </div>
      </div>
      <p className={styles.sheetLine}>{formatQueue(barber)}</p>
      <p className={styles.sheetLine}>{barber.freeSlots.length > 0 ? "Bugun bo'sh:" : "Bugun bo'sh vaqt yo'q"}</p>
      <div className={styles.chips}>
        {barber.freeSlots.map((slot) => (
          <button key={slot} type="button" className={styles.chip} onClick={() => book(slot)}>
            {slot}
          </button>
        ))}
      </div>
      <div className={formStyles.row}>
        <button type="button" className={formStyles.secondaryButton} onClick={openProfile}>
          Profilni ko'rish
        </button>
        <DirectionsButtons lat={barber.lat} lng={barber.lng} />
      </div>
    </BottomSheet>
  )
}
