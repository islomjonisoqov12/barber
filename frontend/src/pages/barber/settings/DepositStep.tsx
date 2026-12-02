import { useState } from 'react'
import OptionCard from '../../../components/OptionCard'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import styles from '../../../styles/Form.module.css'
import { useMainButton } from '../../../telegram/useMainButton'
import type { BarberProfileSave } from '../../../types'

const OPTIONS = [
  { percent: 30, description: 'Mijoz uchun qulay, lekin kelmasa kamroq qoladi' },
  { percent: 50, description: "Tavsiya etiladi — o'rtacha himoya" },
  { percent: 100, description: "Xizmat to'liq oldindan to'lanadi" },
]

interface Props {
  profile: BarberProfileSave
  onSave: (patch: Partial<BarberProfileSave>) => Promise<void>
}

export default function DepositStep({ profile, onSave }: Props) {
  const [percent, setPercent] = useState(profile.depositPercent)
  const { run: save, busy } = useAsyncAction(() => onSave({ depositPercent: percent }))

  useMainButton('Saqlash', save, !busy)

  return (
    <>
      <h1 className={styles.title}>Depozit foizi</h1>
      <p className={styles.hint}>Bron qilishda mijoz xizmat narxining shu qismini oldindan to'laydi.</p>
      {OPTIONS.map((option) => (
        <OptionCard
          key={option.percent}
          icon="💳"
          title={`${option.percent}%`}
          description={option.description}
          selected={percent === option.percent}
          onClick={() => setPercent(option.percent)}
        />
      ))}
    </>
  )
}
