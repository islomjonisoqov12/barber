import { fileUrl } from '../../../api/client'
import DirectionsButtons from '../../../components/DirectionsButtons'
import formStyles from '../../../styles/Form.module.css'
import styles from '../../../styles/Profile.module.css'
import type { BarberDetails } from '../../../types'
import { formatRating } from '../../../utils/format'

const TYPE_LABELS = { BARBERSHOP: 'Sartaroshxona', SALON: "Go'zallik saloni" }

export default function ProfileHeader({ barber }: { barber: BarberDetails }) {
  const experience = barber.experienceYears ? ` · ${barber.experienceYears} yil tajriba` : ''

  return (
    <div className={styles.header}>
      {barber.photoUrl ? (
        <img className={styles.photo} src={fileUrl(barber.photoUrl)} alt="" />
      ) : (
        <span className={styles.photo}>{barber.displayName[0]}</span>
      )}
      <h1 className={styles.name}>{barber.displayName}</h1>
      <p className={styles.meta}>
        {formatRating(barber)} · {TYPE_LABELS[barber.type]}
        {experience}
      </p>
      <p className={styles.meta}>📍 {barber.address}</p>
      {barber.bio && <p className={styles.bio}>{barber.bio}</p>}
      {barber.lat !== null && barber.lng !== null && (
        <div className={formStyles.row}>
          <DirectionsButtons lat={barber.lat} lng={barber.lng} />
        </div>
      )}
    </div>
  )
}
