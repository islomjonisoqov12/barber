import { useState } from 'react'
import OptionCard from '../../../components/OptionCard'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import styles from '../../../styles/Form.module.css'
import { useMainButton } from '../../../telegram/useMainButton'
import type { BarberProfileSave } from '../../../types'

const DEFAULT_RADIUS_KM = '5'

interface Props {
  profile: BarberProfileSave
  onSave: (patch: Partial<BarberProfileSave>) => Promise<void>
  buttonText?: string
}

export default function HomeServiceStep({ profile, onSave, buttonText = 'Davom etish' }: Props) {
  const [enabled, setEnabled] = useState(profile.homeServiceEnabled)
  const [extraPrice, setExtraPrice] = useState(profile.homeServiceExtraPrice?.toString() ?? '')
  const [radiusKm, setRadiusKm] = useState(profile.homeServiceRadiusKm?.toString() ?? DEFAULT_RADIUS_KM)

  const { run: save, busy } = useAsyncAction(() =>
    onSave({
      homeServiceEnabled: enabled,
      homeServiceExtraPrice: enabled ? Number(extraPrice) : null,
      homeServiceRadiusKm: enabled ? Number(radiusKm) : null,
    }),
  )

  useMainButton(buttonText, save, (!enabled || (extraPrice !== '' && radiusKm !== '')) && !busy)

  return (
    <>
      <h1 className={styles.title}>Uyga chaqirish xizmati bormi?</h1>
      <OptionCard
        icon="🏠"
        title="Ha"
        description="Mijozning uyiga borib xizmat qilaman"
        selected={enabled}
        onClick={() => setEnabled(true)}
      />
      <OptionCard
        icon="💈"
        title="Yo'q"
        description="Faqat o'z joyimda qabul qilaman"
        selected={!enabled}
        onClick={() => setEnabled(false)}
      />
      {enabled && (
        <>
          <label className={styles.field}>
            <span className={styles.label}>Uyga borish uchun qo'shimcha narx, so'm</span>
            <input
              className={styles.input}
              type="number"
              inputMode="numeric"
              min={0}
              value={extraPrice}
              onChange={(e) => setExtraPrice(e.target.value)}
            />
          </label>
          <label className={styles.field}>
            <span className={styles.label}>Qancha km gacha borasiz</span>
            <input
              className={styles.input}
              type="number"
              inputMode="numeric"
              min={1}
              max={50}
              value={radiusKm}
              onChange={(e) => setRadiusKm(e.target.value)}
            />
          </label>
        </>
      )}
    </>
  )
}
