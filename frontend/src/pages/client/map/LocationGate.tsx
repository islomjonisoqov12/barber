import { type Coordinates, useGeolocation } from '../../../hooks/useGeolocation'
import formStyles from '../../../styles/Form.module.css'
import styles from '../../../styles/Prompt.module.css'
import { useMainButton } from '../../../telegram/useMainButton'

export default function LocationGate({ onDone }: { onDone: (location: Coordinates | null) => void }) {
  const { locate, locating } = useGeolocation()

  useMainButton(locating ? 'Aniqlanmoqda...' : '📍 Joylashuvni ulashish', async () => onDone(await locate()), !locating)

  return (
    <div className={styles.root}>
      <div className={styles.icon}>📍</div>
      <h1 className={styles.title}>Joylashuvingiz kerak</h1>
      <p className={styles.text}>Yaqin sartaroshlarni ko'rsatish uchun joylashuvingiz kerak.</p>
      <button type="button" className={formStyles.secondaryButton} onClick={() => onDone(null)}>
        Manzilni o'zim qidiraman
      </button>
    </div>
  )
}
